package com.team3.hrbank.department.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

public record DepartmentSearchRequest(

    @Parameter(description = "부서 이름 또는 설명")
    String nameOrDescription,

    @Parameter(description = "이전 페이지 마지막 요소 ID")
    Long idAfter,

    @Parameter(description = "커서 (다음 페이지 시작점)")
    String cursor,

    @Parameter(description = "페이지 크기 (기본값: 10)")
    @Min(
        value = MIN_SIZE,
        message = "페이지 크기는 " + MIN_SIZE + " 이상이어야 합니다."
    )
    @Max(
        value = MAX_SIZE,
        message = "페이지 크기는 " + MAX_SIZE + " 이하여야 합니다."
    )
    @Schema(defaultValue = DEFAULT_SIZE)
    Integer size,

    @Parameter(description = "정렬 필드 (name 또는 establishedDate)")
    @Pattern(
        regexp = "name|establishedDate",
        message = "정렬 기준은 name 또는 establishedDate이어야 합니다."
    )
    @Schema(defaultValue = DEFAULT_SORT_FIELD)
    String sortField,

    @Parameter(description = "정렬 방향 (asc 또는 desc, 기본값: asc)")
    @Pattern(
        regexp = "asc|desc",
        message = "정렬 방향은 asc 또는 desc이어야 합니다."
    )
    @Schema(defaultValue = DEFAULT_SORT_DIRECTION)
    String sortDirection

) {

    // 목록 조회 기본값
    public static final String DEFAULT_SIZE = "10";
    public static final String DEFAULT_SORT_FIELD = "establishedDate";
    public static final String DEFAULT_SORT_DIRECTION = "asc";

    // 목록 조회 페이지 크기 허용 범위
    public static final int MIN_SIZE = 1;
    public static final int MAX_SIZE = 100;

    // 조회 요청 파라미터가 생략된 경우 기본값 적용
    public DepartmentSearchRequest {
        if (size == null) {
            size = Integer.parseInt(DEFAULT_SIZE);
        }

        if (sortField == null || sortField.isBlank()) {
            sortField = DEFAULT_SORT_FIELD;
        }

        if (sortDirection == null || sortDirection.isBlank()) {
            sortDirection = DEFAULT_SORT_DIRECTION;
        }
    }
}
