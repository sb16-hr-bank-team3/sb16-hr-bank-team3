package com.team3.hrbank.backup.repository;

import com.team3.hrbank.backup.dto.request.BackupSortRequest;
import com.team3.hrbank.backup.entity.Backup;
import org.springframework.data.jpa.domain.Specification;

// 백업 이력의 정렬 조건을 생성하는 클래스입니다.
public class BackupSortSpecification {

    public static Specification<Backup> sort(
        BackupSortRequest request
    ) {

        return (root, query, cb) -> {

            // 전체 데이터 개수를 조회하는 COUNT 쿼리에는
            // 정렬 조건을 적용하지 않습니다.
            if (query == null
                || query.getResultType() == Long.class
                || query.getResultType() == long.class) {

                return cb.conjunction();
            }

            // 시작 시간을 기준으로 오름차순 정렬합니다.
            if ("ASC".equals(request.sortDirection())) {

                query.orderBy(
                    cb.asc(root.get("startedAt"))
                );

            } else {

                // 시작 시간을 기준으로 내림차순 정렬합니다.
                query.orderBy(
                    cb.desc(root.get("startedAt"))
                );
            }

            // 검색 조건을 추가하지 않고 정렬만 적용합니다.
            return cb.conjunction();
        };
    }
}
