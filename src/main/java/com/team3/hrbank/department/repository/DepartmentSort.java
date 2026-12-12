package com.team3.hrbank.department.repository;

import org.springframework.data.domain.Sort;

public final class DepartmentSort {

    private static final String DEFAULT_SORT_FIELD = "establishedDate";
    private static final String DEFAULT_SORT_DIRECTION = "asc";

    private DepartmentSort() {
    }

    // 부서 목록 조회 정렬 조건 생성
    public static Sort create(String sortField, String sortDirection) {

        // 정렬 조건이 생략된 경우 기본값 적용
        if (sortField == null || sortField.isBlank()) {
            sortField = DEFAULT_SORT_FIELD;
        }

        if (sortDirection == null || sortDirection.isBlank()) {
            sortDirection = DEFAULT_SORT_DIRECTION;
        }

        // 허용된 정렬 기준만 사용
        String property = switch (sortField) {
            case "name" -> "name";
            case "establishedDate" -> "establishedDate";
            default -> throw new IllegalArgumentException(
                "정렬 기준은 name 또는 establishedDate이어야 합니다."
            );
        };

        // 허용된 정렬 방향만 사용
        Sort.Direction direction = switch (sortDirection) {
            case "asc" -> Sort.Direction.ASC;
            case "desc" -> Sort.Direction.DESC;
            default -> throw new IllegalArgumentException(
                "정렬 방향은 asc 또는 desc이어야 합니다."
            );
        };

        // 동일한 정렬 기준값에 대해 ID를 보조 정렬 기준으로 사용
        return Sort.by(direction, property, "id");
    }
}
