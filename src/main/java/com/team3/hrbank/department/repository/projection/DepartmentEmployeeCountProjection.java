package com.team3.hrbank.department.repository.projection;

// 부서별 직원 수 집계 결과 Projection
public interface DepartmentEmployeeCountProjection {

    Long getDepartmentId();

    Long getEmployeeCount();
}
