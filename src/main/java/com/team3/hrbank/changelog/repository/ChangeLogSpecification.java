package com.team3.hrbank.changelog.repository;

import com.team3.hrbank.changelog.dto.request.ChangeLogSearchRequest;
import com.team3.hrbank.changelog.entity.ChangeLog;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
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

            // 이력이 생긴 시각이 기간 안에 있어야 한다
            if (request.atFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), request.atFrom()));
            }
            if (request.atTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), request.atTo()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
