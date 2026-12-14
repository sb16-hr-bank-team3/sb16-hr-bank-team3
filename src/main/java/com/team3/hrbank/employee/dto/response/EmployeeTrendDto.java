package com.team3.hrbank.employee.dto.response;

import java.time.LocalDate;

// 시점별 직원 수와 이전 시점 대비 증감
public record EmployeeTrendDto(
    LocalDate date,
    long count,
    long change,
    double changeRate
) {
}
