package com.team3.hrbank.backup.repository;

import com.team3.hrbank.backup.dto.request.BackupPageRequest;
import com.team3.hrbank.backup.dto.request.BackupSortRequest;
import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.entity.BackupStatus;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.format.DateTimeParseException;

public class BackupCursorSpecification {

    public static Specification<Backup> after(
        BackupPageRequest pageRequest,
        BackupSortRequest sortRequest
    ) {

        return (root, query, cb) -> {

            Long idAfter = pageRequest.idAfter();
            String cursor = pageRequest.cursor();

            // 커서와 ID가 없으면 첫 페이지를 조회합니다.
            if (idAfter == null && cursor == null) {
                return cb.conjunction();
            }

            // 다음 페이지 조회에는 커서와 ID가 모두 필요합니다.
            if (idAfter == null || cursor == null || cursor.isBlank()) {
                throw new IllegalArgumentException(
                    "cursor와 idAfter는 함께 전달해야 합니다."
                );
            }

            boolean ascending =
                "ASC".equals(sortRequest.sortDirection());

            // 정렬값이 동일한 경우 ID를 기준으로 다음 데이터를 조회합니다.
            Predicate idCondition = ascending
                ? cb.greaterThan(root.<Long>get("id"), idAfter)
                : cb.lessThan(root.<Long>get("id"), idAfter);

            try {

                return switch (sortRequest.sortField()) {

                    // 시작 시간을 기준으로 다음 페이지를 조회합니다.
                    case "startedAt" -> compare(
                        cb,
                        root.<Instant>get("startedAt"),
                        Instant.parse(cursor),
                        idCondition,
                        ascending
                    );

                    // 종료 시간 정렬은 NULL 처리까지 고려합니다.
                    case "endedAt" -> {

                        Path<Instant> endedAt = root.get("endedAt");

                        // 종료 시간이 NULL인 구간에서는
                        // ID를 기준으로 다음 데이터를 조회합니다.
                        if ("null".equals(cursor)) {
                            yield cb.and(
                                cb.isNull(endedAt),
                                idCondition
                            );
                        }

                        // 종료 시간이 있는 데이터 이후에는
                        // 종료 시간이 NULL인 데이터도 조회합니다.
                        yield cb.or(
                            compare(
                                cb,
                                endedAt,
                                Instant.parse(cursor),
                                idCondition,
                                ascending
                            ),
                            cb.isNull(endedAt)
                        );
                    }

                    // 백업 상태를 기준으로 다음 페이지를 조회합니다.
                    case "status" -> compare(
                        cb,
                        root.<BackupStatus>get("status"),
                        BackupStatus.valueOf(cursor),
                        idCondition,
                        ascending
                    );

                    default -> throw new IllegalArgumentException(
                        "지원하지 않는 정렬 기준입니다."
                    );
                };

            } catch (DateTimeParseException | IllegalArgumentException e) {

                throw new IllegalArgumentException(
                    "유효하지 않은 커서입니다.",
                    e
                );
            }
        };
    }

    // 정렬값과 ID를 함께 비교하는 공통 메서드입니다.
    private static <T extends Comparable<? super T>> Predicate compare(
        CriteriaBuilder cb,
        Path<T> path,
        T cursor,
        Predicate idCondition,
        boolean ascending
    ) {

        // 정렬 방향에 따라 커서 이후의 데이터를 찾습니다.
        Predicate valueCondition = ascending
            ? cb.greaterThan(path, cursor)
            : cb.lessThan(path, cursor);

        // 정렬값이 동일하다면 ID로 비교하여
        // 페이지 사이의 중복과 누락을 방지합니다.
        return cb.or(
            valueCondition,
            cb.and(
                cb.equal(path, cursor),
                idCondition
            )
        );
    }
}
