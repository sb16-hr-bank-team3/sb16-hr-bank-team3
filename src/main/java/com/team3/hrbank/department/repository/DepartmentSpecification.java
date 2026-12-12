package com.team3.hrbank.department.repository;

import com.team3.hrbank.department.entity.Department;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.data.jpa.domain.Specification;

public final class DepartmentSpecification {

    private DepartmentSpecification() {
    }

    // 부서 이름 또는 설명을 기준으로 부분 일치 검색
    public static Specification<Department> nameOrDescriptionContains(
        String keyword
    ) {
        return (root, query, criteriaBuilder) -> {

            // 검색 조건이 없으면 전체 부서를 조회 대상으로 설정
            if (keyword == null || keyword.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            // 검색어 앞뒤 공백 제거 및 소문자 변환
            Expression<String> searchKeyword = criteriaBuilder.lower(
                criteriaBuilder.literal(keyword.strip())
            );

            // 부서 이름 또는 설명 중 하나라도 일치하면 조회
            return criteriaBuilder.or(
                criteriaBuilder.gt(
                    criteriaBuilder.locate(
                        criteriaBuilder.lower(root.<String>get("name")),
                        searchKeyword
                    ),
                    0
                ),
                criteriaBuilder.gt(
                    criteriaBuilder.locate(
                        criteriaBuilder.lower(root.<String>get("description")),
                        searchKeyword
                    ),
                    0
                )
            );
        };
    }

    // 이전 페이지의 마지막 요소 이후부터 조회하기 위한 커서 조건 생성
    public static Specification<Department> afterCursor(
        String sortField,
        String cursor,
        Long idAfter,
        boolean asc
    ) {

        boolean hasCursor = cursor != null && !cursor.isBlank();
        boolean hasIdAfter = idAfter != null;

        // 최초 페이지 조회
        if (!hasCursor && !hasIdAfter) {
            return (root, query, criteriaBuilder) ->
                criteriaBuilder.conjunction();
        }

        // 커서와 이전 페이지 마지막 ID는 함께 전달되어야 함
        if (hasCursor != hasIdAfter) {
            throw new IllegalArgumentException(
                "cursor와 idAfter는 함께 보내야 합니다."
            );
        }

        // 유효하지 않은 ID 검증
        if (idAfter <= 0) {
            throw new IllegalArgumentException(
                "이전 페이지 마지막 요소 ID는 1 이상이어야 합니다."
            );
        }

        // 정렬 기준에 맞는 커서 데이터 타입 적용
        return switch (sortField) {
            case "name" ->
                compareCursor("name", cursor, idAfter, asc);

            case "establishedDate" ->
                compareCursor(
                    "establishedDate",
                    parseDateCursor(cursor),
                    idAfter,
                    asc
                );

            default -> throw new IllegalArgumentException(
                "정렬 기준은 name 또는 establishedDate이어야 합니다."
            );
        };
    }

    // 설립일 커서 문자열을 LocalDate로 변환
    private static LocalDate parseDateCursor(String cursor) {

        try {
            return LocalDate.parse(cursor);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                "설립일 커서 형식이 올바르지 않습니다.", e
            );
        }
    }

    // 주 정렬 기준값과 ID를 활용한 복합 커서 비교
    private static <T extends Comparable<? super T>>
    Specification<Department> compareCursor(
        String field,
        T cursorValue,
        Long idAfter,
        boolean asc
    ) {

        return (root, query, criteriaBuilder) -> {

            Path<T> path = root.get(field);
            Path<Long> id = root.get("id");

            // 주 정렬 기준값이 커서 이후에 있는 경우
            Predicate valuePassed = asc
                ? criteriaBuilder.greaterThan(path, cursorValue)
                : criteriaBuilder.lessThan(path, cursorValue);

            // 주 정렬 기준값이 동일한 경우 ID 비교
            Predicate idPassed = asc
                ? criteriaBuilder.greaterThan(id, idAfter)
                : criteriaBuilder.lessThan(id, idAfter);

            return criteriaBuilder.or(
                valuePassed,
                criteriaBuilder.and(
                    criteriaBuilder.equal(path, cursorValue),
                    idPassed
                )
            );
        };
    }
}
