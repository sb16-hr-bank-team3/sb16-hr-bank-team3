package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.dto.request.BackupPageRequest;
import com.team3.hrbank.backup.dto.request.BackupSearchRequest;
import com.team3.hrbank.backup.dto.request.BackupSortRequest;
import com.team3.hrbank.backup.dto.response.BackupDto;
import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.mapper.BackupMapper;
import com.team3.hrbank.backup.repository.BackupCursorSpecification;
import com.team3.hrbank.backup.repository.BackupRepository;
import com.team3.hrbank.backup.repository.BackupSpecification;
import com.team3.hrbank.backup.repository.BackupSortSpecification;
import com.team3.hrbank.global.dto.CursorPageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BackupQueryServiceImpl implements BackupQueryService {

    private final BackupRepository backupRepository;
    private final BackupMapper backupMapper;

    // 기존 목록 조회 메서드입니다.
    @Override
    public Page<BackupDto> findAll(
        BackupSearchRequest request,
        BackupSortRequest sortRequest,
        Pageable pageable
    ) {

        Specification<Backup> specification =
            BackupSpecification.search(request)
                .and(BackupSortSpecification.sort(sortRequest));

        return backupRepository
            .findAll(specification, pageable)
            .map(backupMapper::toDto);
    }

    // 커서 기반 페이지네이션을 적용합니다.
    @Override
    public CursorPageResponse<BackupDto> findAll(
        BackupSearchRequest request,
        BackupSortRequest sortRequest,
        BackupPageRequest pageRequest
    ) {

        int size = pageRequest.size();

        // 페이지 크기의 유효성을 검증합니다.
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                "페이지 크기는 1 이상 100 이하여야 합니다."
            );
        }

        // 전체 검색 결과에 대한 조건을 생성합니다.
        Specification<Backup> searchSpecification =
            BackupSpecification.search(request);

        // 검색, 커서, 정렬 조건을 결합합니다.
        Specification<Backup> specification =
            searchSpecification
                .and(BackupCursorSpecification.after(
                    pageRequest,
                    sortRequest
                ))
                .and(BackupSortSpecification.sort(sortRequest));

        // 다음 페이지 존재 여부를 확인하기 위해
        // 요청한 크기보다 한 건 더 조회합니다.
        List<Backup> backups = backupRepository
            .findAll(
                specification,
                PageRequest.of(0, size + 1)
            )
            .getContent();

        // 요청 크기보다 조회 결과가 많으면
        // 다음 페이지가 존재한다는 의미입니다.
        boolean hasNext = backups.size() > size;

        // 요청한 페이지 크기만큼만 DTO로 변환합니다.
        List<BackupDto> content = backups.stream()
            .limit(size)
            .map(backupMapper::toDto)
            .toList();

        // 커서 조건을 제외한 전체 검색 결과 개수를 조회합니다.
        // 페이지가 이동하더라도 전체 개수는 유지됩니다.
        long totalElements =
            backupRepository.count(searchSpecification);

        String nextCursor = null;
        Long nextIdAfter = null;

        // 다음 페이지가 존재하면 마지막 요소를 기준으로
        // 다음 요청에 사용할 커서와 ID를 생성합니다.
        if (hasNext && !content.isEmpty()) {

            BackupDto last = content.get(content.size() - 1);

            nextCursor = createCursor(last, sortRequest);
            nextIdAfter = last.id();
        }

        // FE에서 사용하는 공통 페이지 응답 DTO를 반환합니다.
        return new CursorPageResponse<>(
            content,
            nextCursor,
            nextIdAfter,
            size,
            totalElements,
            hasNext
        );
    }

    // 현재 정렬 기준에 맞는 다음 페이지 커서를 생성합니다.
    private String createCursor(
        BackupDto backup,
        BackupSortRequest sortRequest
    ) {

        return switch (sortRequest.sortField()) {

            case "startedAt" ->
                backup.startedAt().toString();

            // 종료 시간이 NULL인 경우에도
            // FE에서 다음 페이지를 요청할 수 있도록
            // 문자열 "null"을 반환합니다.
            case "endedAt" ->
                backup.endedAt() == null
                    ? "null"
                    : backup.endedAt().toString();

            case "status" ->
                backup.status().name();

            default -> throw new IllegalArgumentException(
                "지원하지 않는 정렬 기준입니다."
            );
        };
    }
}
