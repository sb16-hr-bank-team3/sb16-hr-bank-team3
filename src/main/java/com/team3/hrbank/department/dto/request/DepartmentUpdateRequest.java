package com.team3.hrbank.department.dto.request;

import java.time.LocalDate;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DepartmentUpdateRequest(

    @Pattern(
        regexp = "(?sU).*\\S.*",
        message = "부서 이름은 공백으로만 구성될 수 없습니다."
    )
    @Size(max = 100, message = "부서 이름은 100자 이하여야 합니다.")
    String name,

    String description,

    LocalDate establishedDate

) {
}
