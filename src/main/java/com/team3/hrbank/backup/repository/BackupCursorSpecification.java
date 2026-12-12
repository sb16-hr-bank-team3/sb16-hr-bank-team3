package com.team3.hrbank.backup.repository;

import com.team3.hrbank.backup.dto.request.BackupPageRequest;
import com.team3.hrbank.backup.dto.request.BackupSortRequest;
import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.entity.BackupStatus;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.format.DateTimeParseException;

public class BackupCursorSpecification {

    public static Specification<Backup> after(
        BackupPageRequest pageRequest,
        BackupSortRequest sortRequest
    ) {

        Long idAfter = pageRequest.idAfter();
        String cursor = pageRequest.cursor();

        // 커서와 ID가 없으면 첫 페이지를 조회합니다.
        if (idAfter == null && cursor == null) {
            return (root, query, cb) -> cb.conjunction();
        }

        // Repository를 호출하기 전에 요청값을 검증합니다.
        if (idAfter == null || cursor == null || cursor.isBlank()) {
            throw new IllegalArgumentException(
                "cursor와 idAfter는 함께 전달해야 합니다."
            );
        }

        boolean ascending =
            "ASC".equals(sortRequest.sortDirection());

        try {

            // 커서의 형식 검증 및 타입 변환을
            // Specification 실행 전에 수행합니다.
            return switch (sortRequest.sortField()) {

                case "startedAt" -> afterValue(
                    "startedAt",
                    Instant.parse(cursor),
                    idAfter,
                    ascending,
                    false
                );

                case "endedAt" -> {

                    // 종료 시간이 NULL인 구간에서는
                    // ID를 기준으로 다음 데이터를 조회합니다.
                    if ("null".equals(cursor)) {

                        yield (root, query, cb) -> cb.and(
                            cb.isNull(root.get("endedAt")),
                            compareId(cb, root, idAfter, ascending)
                        );
                    }

                    // 종료 시간이 있는 구간 이후에는
                    // NULL 데이터도 조회할 수 있도록 합니다.
                    yield afterValue(
                        "endedAt",
                        Instant.parse(cursor),
                        idAfter,
                        ascending,
                        true
                    );
                }

                case "status" -> afterValue(
                    "status",
                    BackupStatus.valueOf(cursor),
                    idAfter,
                    ascending,
                    false
                );

                default -> throw new IllegalArgumentException(
                    "지원하지 않는 정렬 기준입니다."
                );
            };

        } catch (DateTimeParseException | IllegalArgumentException e) {

            // 기존 GlobalExceptionHandler에서
            // 400 Bad Request로 처리할 수 있도록 합니다.
            throw new IllegalArgumentException(
                "유효하지 않은 커서입니다.",
                e
            );
        }
    }

    // 정렬값과 ID를 함께 비교하는 조회 조건을 생성합니다.
    private static <T extends Comparable<? super T>>
    Specification<Backup> afterValue(
        String field,
        T cursor,
        Long idAfter,
        boolean ascending,
        boolean includeNull
    ) {

        return (root, query, cb) -> {

            Path<T> path = root.get(field);

            // 정렬 방향에 맞춰 커서 이후의 데이터를 조회합니다.
            Predicate valueCondition = ascending
                ? cb.greaterThan(path, cursor)
                : cb.lessThan(path, cursor);

            // 정렬값이 동일하면 ID를 기준으로 비교합니다.
            Predicate condition = cb.or(
                valueCondition,
                cb.and(
                    cb.equal(path, cursor),
                    compareId(cb, root, idAfter, ascending)
                )
            );

            // 종료 시간 정렬에서는 NULL 데이터도 포함합니다.
            if (includeNull) {
                return cb.or(
                    condition,
                    cb.isNull(path)
                );
            }

            return condition;
        };
    }

    // 동일한 정렬값을 가진 데이터의 ID를 비교합니다.
    private static Predicate compareId(
        CriteriaBuilder cb,
        Root<Backup> root,
        Long idAfter,
        boolean ascending
    ) {

        return ascending
            ? cb.greaterThan(root.<Long>get("id"), idAfter)
            : cb.lessThan(root.<Long>get("id"), idAfter);
    }
}
