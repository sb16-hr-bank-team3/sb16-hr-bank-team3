package com.team3.hrbank.changelog.service;

import com.team3.hrbank.changelog.dto.request.ChangeLogCountRequest;
import com.team3.hrbank.changelog.dto.request.ChangeLogDiffRequest;
import com.team3.hrbank.changelog.dto.request.ChangeLogSearchRequest;
import com.team3.hrbank.changelog.dto.response.ChangeLogDetailDto;
import com.team3.hrbank.changelog.dto.response.ChangeLogDto;
import com.team3.hrbank.changelog.entity.ChangeLog;
import com.team3.hrbank.changelog.entity.ChangeLogType;
import com.team3.hrbank.changelog.mapper.ChangeLogMapper;
import com.team3.hrbank.changelog.repository.ChangeLogRepository;
import com.team3.hrbank.changelog.repository.ChangeLogSpecification;
import com.team3.hrbank.employee.entity.Employee;
import com.team3.hrbank.global.dto.CursorPageResponse;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ChangeLogServiceImpl implements ChangeLogService {

    private final ChangeLogRepository changeLogRepository;
    private final ChangeLogMapper changeLogMapper;

    @Override
    public void create(ChangeLogType type, Employee employee, String memo, String ipAddress,
        List<ChangeLogDiffRequest> diffs) {
        // 1. 수정 이력 본체를 만든다 (사번은 엔티티에서 직원 정보로 남긴다)
        ChangeLog changeLog = new ChangeLog(employee, type, memo, ipAddress);

        // 2. 변경 항목을 이력에 붙인다
        for (ChangeLogDiffRequest diff : diffs) {
            changeLog.addDiff(diff.propertyName(), diff.before(), diff.after());
        }

        // 3. 저장한다 (cascade 설정으로 변경 항목도 함께 저장된다)
        changeLogRepository.save(changeLog);
    }

    @Override
    @Transactional(readOnly = true)
    public CursorPageResponse<ChangeLogDto> findAll(ChangeLogSearchRequest request) {
        validateCursorPair(request.cursor(), request.idAfter());
        boolean sortByIp = toSortByIp(request.sortField());
        boolean asc = toAsc(request.sortDirection());
        String field = sortByIp ? "ipAddress" : "createdAt";
        int size = request.size();

        // 1. 검색 조건 (전체 개수는 커서와 상관없이 이 조건으로만 센다)
        Specification<ChangeLog> searchSpec = ChangeLogSpecification.search(request);
        long totalElements = changeLogRepository.count(searchSpec);

        // 2. 커서 조건: 이전 페이지 마지막 요소 다음부터
        Specification<ChangeLog> cursorSpec = sortByIp
            ? ChangeLogSpecification.afterCursor(field, request.cursor(), request.idAfter(), asc)
            : ChangeLogSpecification.afterCursor(field, toDateTime(request.cursor()), request.idAfter(), asc);

        // 3. 정렬: 정렬 값이 같으면 id로 순서를 정한다
        Sort.Direction direction = asc ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(direction, field).and(Sort.by(direction, "id"));

        // 4. 다음 페이지가 있는지 알기 위해 size보다 1개 더 가져온다
        List<ChangeLog> rows = changeLogRepository
            .findAll(searchSpec.and(cursorSpec), PageRequest.of(0, size + 1, sort))
            .getContent();
        boolean hasNext = rows.size() > size;
        List<ChangeLog> page = hasNext ? rows.subList(0, size) : rows;

        // 5. 다음 요청에 쓸 커서는 이번 페이지 마지막 요소의 값이다
        String nextCursor = null;
        Long nextIdAfter = null;
        if (hasNext) {
            ChangeLog last = page.get(page.size() - 1);
            nextCursor = sortByIp ? last.getIpAddress() : last.getCreatedAt().toString();
            nextIdAfter = last.getId();
        }

        List<ChangeLogDto> content = page.stream()
            .map(changeLogMapper::toDto)
            .toList();
        return new CursorPageResponse<>(content, nextCursor, nextIdAfter, size, totalElements, hasNext);
    }

    // 수정 이력 하나를 변경 상세(diffs)와 함께 조회한다
    @Override
    @Transactional(readOnly = true)
    public ChangeLogDetailDto findById(Long id) {
        // 없는 id면 공통 예외 처리기에서 404로 응답한다
        ChangeLog changeLog = changeLogRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("수정 이력을 찾을 수 없습니다: " + id));
        return changeLogMapper.toDetailDto(changeLog);
    }

    // 기간 안의 수정 이력 건수를 조회한다 (대시보드용)
    @Override
    @Transactional(readOnly = true)
    public long count(ChangeLogCountRequest request) {
        // 1. 기간이 없으면 최근 7일(7일 전 ~ 현재)로 정한다
        Instant to = request.toDate() != null ? request.toDate() : Instant.now();
        Instant from = request.fromDate() != null ? request.fromDate() : to.minus(7, ChronoUnit.DAYS);

        // 2. 시작이 종료보다 늦으면 공통 예외 처리기에서 400으로 응답한다
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("시작 일시는 종료 일시보다 늦을 수 없습니다.");
        }

        // 3. 이력 시각(LocalDateTime)과 비교하도록 목록 조회와 같은 서버 시간대로 바꿔 센다
        return changeLogRepository.countByCreatedAtBetween(
            LocalDateTime.ofInstant(from, ZoneId.systemDefault()),
            LocalDateTime.ofInstant(to, ZoneId.systemDefault())
        );
    }

    // 정렬 기준은 at(이력 시각) 또는 ipAddress만 허용한다
    private boolean toSortByIp(String sortField) {
        if ("at".equals(sortField)) {
            return false;
        }
        if ("ipAddress".equals(sortField)) {
            return true;
        }
        throw new IllegalArgumentException("정렬 기준은 at 또는 ipAddress만 가능합니다: " + sortField);
    }

    // 정렬 방향은 asc 또는 desc만 허용한다
    private boolean toAsc(String sortDirection) {
        if ("asc".equalsIgnoreCase(sortDirection)) {
            return true;
        }
        if ("desc".equalsIgnoreCase(sortDirection)) {
            return false;
        }
        throw new IllegalArgumentException("정렬 방향은 asc 또는 desc만 가능합니다: " + sortDirection);
    }

    // at 정렬일 때 커서는 이전 페이지 마지막 이력의 시각이다
    private LocalDateTime toDateTime(String cursor) {
        if (cursor == null || cursor.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(cursor);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("커서 형식이 올바르지 않습니다: " + cursor);
        }
    }

    // cursor와 idAfter는 한 쌍으로 받는다 (하나만 오면 정렬 값이 같은 이력이 다음 페이지에서 빠질 수 있다)
    private void validateCursorPair(String cursor, Long idAfter) {
        boolean hasCursor = cursor != null && !cursor.isBlank();
        boolean hasIdAfter = idAfter != null;
        if (hasCursor != hasIdAfter) {
            throw new IllegalArgumentException("cursor와 idAfter는 함께 보내야 합니다.");
        }
    }
}
