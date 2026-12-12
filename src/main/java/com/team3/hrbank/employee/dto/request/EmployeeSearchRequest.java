package com.team3.hrbank.employee.dto.request;

import com.team3.hrbank.employee.entity.EmployeeStatus;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record EmployeeSearchRequest (

    // Swagger API 문서를 참고하여 반영함
    @Parameter(description = "직원 이름 또는 이메일")
    String nameOrEmail,

    @Parameter(description = "사원 번호")
    String employeeNumber,

    @Parameter(description = "부서 이름")
    String departmentName,

    @Parameter(description = "직함")
    String position,

    @Parameter(description = "입사일 시작")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate hireDateFrom,

    @Parameter(description = "입사일 종료")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate hireDateTo,

    @Parameter(description = "상태 (재직중, 휴직중, 퇴사")
    EmployeeStatus status,

    @Parameter(description = "이전 페이지 마지막 요소 ID")
    Long idAfter,

    @Parameter(description = "커서 (다음 페이지 시작점)")
    String cursor,

    @Parameter(description = "페이지 크기 (기본값: 10)")
    @Min(1) @Max(100)
    @Schema(defaultValue = DEFAULT_SIZE)
    Integer size,

    @Parameter(description = "정렬 필드 (name, employeeNumber, hireDate)")
    @Schema(defaultValue = DEFAULT_SORT_FIELD)
    String sortField,

    @Parameter(description = "정렬 방향 (asc 또는 desc, 기본값: asc)")
    @Schema(defaultValue = DEFAULT_SORT_DIRECTION)
    String sortDirection

) {

    // 기본값을 상수로 관리
    public static final String DEFAULT_SIZE = "10";
    public static final String DEFAULT_SORT_FIELD = "name";
    public static final String DEFAULT_SORT_DIRECTION = "asc";

    // 기본값 설정
    public EmployeeSearchRequest {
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

    // 입사일 범위 검증
    @AssertTrue(message = "입사일 시작일은 종료일보다 늦을 수 없습니다.")
    public boolean isHireDateRangeValid() {
        if (hireDateFrom == null || hireDateTo == null) {
            return true;
        }
        return !hireDateFrom.isAfter(hireDateTo);
    }
}
