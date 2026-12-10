package com.team3.hrbank.changelog.repository;

import com.team3.hrbank.changelog.dto.request.ChangeLogSearchRequest;
import com.team3.hrbank.changelog.entity.ChangeLog;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.data.jpa.domain.Specification;

// 수정 이력 목록 조회 검색 조건: 값이 들어온 조건만 AND로 묶는다
public final class ChangeLogSpecification {

    private ChangeLogSpecification() {
    }

    public static Specification<ChangeLog> search(ChangeLogSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 사번, 메모, IP 주소는 일부만 맞아도 검색된다
            if (hasText(request.employeeNumber())) {
                predicates.add(cb.like(root.get("employeeNumber"), "%" + request.employeeNumber() + "%"));
            }
            if (hasText(request.memo())) {
                predicates.add(cb.like(root.get("memo"), "%" + request.memo() + "%"));
            }
            if (hasText(request.ipAddress())) {
                predicates.add(cb.like(root.get("ipAddress"), "%" + request.ipAddress() + "%"));
            }

            // 유형은 정확히 일치해야 한다
            if (request.type() != null) {
                predicates.add(cb.equal(root.get("type"), request.type()));
            }

            // 이력이 생긴 시각이 기간 안에 있어야 한다 (Instant를 서버 시간대 기준 LocalDateTime으로 바꿔 비교)
            if (request.atFrom() != null) {
                LocalDateTime from = LocalDateTime.ofInstant(request.atFrom(), ZoneId.systemDefault());
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
            }
            if (request.atTo() != null) {
                LocalDateTime to = LocalDateTime.ofInstant(request.atTo(), ZoneId.systemDefault());
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), to));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    // 커서 조건: 이전 페이지 마지막 요소 다음부터 가져온다 (정렬 값이 같으면 id로 순서를 정한다)
    public static <T extends Comparable<? super T>> Specification<ChangeLog> afterCursor(
        String field, T cursorValue, Long idAfter, boolean asc) {
        return (root, query, cb) -> {
            if (cursorValue == null && idAfter == null) {
                return cb.conjunction();
            }

            Path<Long> id = root.get("id");
            Predicate idPassed = (idAfter == null) ? null
                : asc ? cb.greaterThan(id, idAfter) : cb.lessThan(id, idAfter);
            if (cursorValue == null) {
                return idPassed;
            }

            Path<T> path = root.get(field);
            Predicate valuePassed = asc ? cb.greaterThan(path, cursorValue) : cb.lessThan(path, cursorValue);
            if (idPassed == null) {
                return valuePassed;
            }
            return cb.or(valuePassed, cb.and(cb.equal(path, cursorValue), idPassed));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
