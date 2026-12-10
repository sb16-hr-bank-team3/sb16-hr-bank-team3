package com.team3.hrbank.department.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DepartmentCreateRequest(

    @NotBlank(message = "부서 이름은 필수입니다.")
    @Size(max = 100, message = "부서 이름은 100자 이하여야 합니다.")
    String name,

    String description,

    @NotNull(message = "부서 설립일은 필수입니다.")
    LocalDate establishedDate

) {
}
