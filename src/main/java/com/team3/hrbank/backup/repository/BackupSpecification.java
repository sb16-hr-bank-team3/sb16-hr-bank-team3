package com.team3.hrbank.backup.repository;

import com.team3.hrbank.backup.dto.request.BackupSearchRequest;
import com.team3.hrbank.backup.entity.Backup;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// 백업 이력의 동적 검색 조건을 생성하는 클래스입니다.
public class BackupSpecification {

    // Specification은, 검색 조건에 따라 SQL의 WHERE 절을 동적으로 만들어 주는 기능입니다.
    public static Specification<Backup> search(
        BackupSearchRequest request
    ) {

        return (root, query, cb) -> {

            // 사용자가 전달한 검색 조건들을 저장합니다.
            List<Predicate> predicates = new ArrayList<>();

            // 작업자: 대소문자를 구분하지 않는 부분 일치 검색
            if (request.worker() != null
                && !request.worker().isBlank()) {

                predicates.add(
                    cb.gt(
                        cb.locate(
                            cb.lower(root.<String>get("worker")),
                            request.worker().strip()
                                .toLowerCase(Locale.ROOT)
                        ),
                        0
                    )
                );
            }

            // 백업 상태: 완전 일치 검색
            if (request.status() != null) {

                predicates.add(
                    cb.equal(
                        root.get("status"),
                        request.status()
                    )
                );
            }

            // 시작 시간 하한: 전달받은 시간 이상
            if (request.startedAtFrom() != null) {

                predicates.add(
                    cb.greaterThanOrEqualTo(
                        root.<Instant>get("startedAt"),
                        request.startedAtFrom()
                    )
                );
            }

            // 시작 시간 상한: 전달받은 시간 이하
            if (request.startedAtTo() != null) {

                predicates.add(
                    cb.lessThanOrEqualTo(
                        root.<Instant>get("startedAt"),
                        request.startedAtTo()
                    )
                );
            }

            // 모든 검색 조건을 AND로 결합합니다.
            // 검색 조건이 없다면 전체 이력이 조회 대상이 됩니다.
            return cb.and(
                predicates.toArray(Predicate[]::new)
            );
        };
    }
}
