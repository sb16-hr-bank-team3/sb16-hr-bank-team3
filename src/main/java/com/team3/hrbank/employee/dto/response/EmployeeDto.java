package com.team3.hrbank.employee.dto.response;

import com.team3.hrbank.employee.entity.EmployeeStatus;

import java.time.LocalDate;

public record EmployeeDto(
    Long id,
    String name,
    String email,
    String employeeNumber,
    Long departmentId,
    String departmentName,
    String position,
    LocalDate hireDate,
    EmployeeStatus status,
    Long profileImageId
    ) {

}
