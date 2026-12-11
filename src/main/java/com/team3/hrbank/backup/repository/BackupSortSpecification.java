package com.team3.hrbank.backup.repository;

import com.team3.hrbank.backup.dto.request.BackupSortRequest;
import com.team3.hrbank.backup.entity.Backup;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import org.springframework.data.jpa.domain.Specification;

// 백업 이력의 정렬 조건을 생성하는 클래스입니다.
public class BackupSortSpecification {

    public static Specification<Backup> sort(
        BackupSortRequest request
    ) {

        return (root, query, cb) -> {

            // COUNT 쿼리에는 정렬 조건을 적용하지 않습니다.
            if (query == null
                || query.getResultType() == Long.class
                || query.getResultType() == long.class) {

                return cb.conjunction();
            }

            // 오름차순 여부를 판단합니다.
            boolean ascending = "ASC".equals(
                request.sortDirection()
            );

            // 사용자가 선택한 정렬 기준을 적용합니다.
            Order sortOrder = ascending
                ? cb.asc(root.get(request.sortField()))
                : cb.desc(root.get(request.sortField()));

            // 정렬값이 동일하면 ID를 추가 정렬 기준으로 사용합니다.
            // ID의 정렬 방향은 기본 정렬 방향과 동일하게 적용합니다.
            Order idOrder = ascending
                ? cb.asc(root.get("id"))
                : cb.desc(root.get("id"));

            if ("endedAt".equals(request.sortField())) {

                // 종료 시간이 null이면 1, 아니면 0을 부여합니다.
                Expression<Integer> nullOrder =
                    cb.<Integer>selectCase()
                        .when(
                            cb.isNull(root.get("endedAt")),
                            1
                        )
                        .otherwise(0);

                // null 처리 → 종료 시간 → ID 순서로 정렬합니다.
                query.orderBy(
                    cb.asc(nullOrder),
                    sortOrder,
                    idOrder
                );

            } else {

                // 시작 시간 또는 작업 상태 → ID 순서로 정렬합니다.
                query.orderBy(
                    sortOrder,
                    idOrder
                );
            }

            // 검색 조건은 추가하지 않고 정렬만 적용합니다.
            return cb.conjunction();
        };
    }
}
