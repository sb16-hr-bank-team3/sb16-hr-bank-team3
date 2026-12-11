package com.team3.hrbank.employee.dto.response;

public record EmployeeDistributionDto(
    String groupKey,        // 부서명 또는 직함
    long count,             // 직원 수
    double precentage       // 전체 대비 비율 (소수점 둘째 자리)
) {
}
