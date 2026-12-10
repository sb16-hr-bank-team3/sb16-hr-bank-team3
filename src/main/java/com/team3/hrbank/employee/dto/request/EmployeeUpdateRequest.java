package com.team3.hrbank.employee.dto.request;

import com.team3.hrbank.employee.entity.EmployeeStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record EmployeeUpdateRequest (
    @NotBlank(message = "이름은 필수입니다.")
    @Size(max = 50, message = "이름은 50자 이하여야 합니다.")
    String name,

    @NotBlank(message = "이메일은 필수입니다.")
    @Email(message = "이메일 형식이 올바르지 않습니다.")
    @Size(max = 254, message = "이메일은 254자 이하여야 합니다.")
    String email,

    @NotNull(message = "부서는 필수입니다.")
    Long departmentId,

    @NotBlank(message = "직함은 필수입니다.")
    @Size(max = 50, message = "직함은 50자 이하여야 합니다.")
    String position,

    @NotNull(message = "입사일은 필수입니다.")
    LocalDate hireDate,

    @NotNull(message = "상태는 필수입니다.")
    EmployeeStatus status,

    @Size(max = 500, message = "메모는 500자 이하여야 합니다.")
    String memo
){
}
