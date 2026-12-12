package com.team3.hrbank.employee.dto.request;

import com.team3.hrbank.employee.entity.EmployeeStatus;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;

public record EmployeeDistributionRequest(

    @Parameter(
        description = "그룹화 기준 (department: 부서별, position: 직무별, 기본값: department)")
    @Pattern(regexp = "department|position", message = "그룹화 기준(department, position)이 아닙니다.")
    @Schema(defaultValue = DEFAULT_GROUP_BY)
    String groupBy,

    @Parameter(description = "직원 상태 (재직중, 휴직중, 퇴사, 기본값: 재직중)")
    @Schema(defaultValue = DEFAULT_STATUS)
    EmployeeStatus status

) {

    // 기본값을 문자열이 아닌 상수로 관리
    public static final String DEFAULT_GROUP_BY = "department";
    public static final String DEFAULT_STATUS = "ACTIVE";

    // 기본값 적용
    public EmployeeDistributionRequest {
        if (groupBy == null || groupBy.isBlank()) {
            groupBy = DEFAULT_GROUP_BY;
        }
        if (status == null) {
            status = EmployeeStatus.valueOf(DEFAULT_STATUS);   // 분포는 기본적으로 재직자만
        }
    }
}
