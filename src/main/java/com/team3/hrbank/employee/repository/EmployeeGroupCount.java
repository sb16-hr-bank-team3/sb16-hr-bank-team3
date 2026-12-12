package com.team3.hrbank.employee.repository;

// DB 집계 결과(그룹명, 직원 수)를 담는 내부용 객체
public record EmployeeGroupCount(
    String groupKey,
    Long count
) {
}
