package com.team3.hrbank.employee.dto.request;

import com.team3.hrbank.employee.entity.EmployeeStatus;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.AssertTrue;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record EmployeeCountRequest (

    @Parameter(description = "직원 상태 (ACTIVE, ON_LEAVE, RESIGNED)")
    EmployeeStatus status,

    @Parameter(description = "입사일 시작 (미지정 시 전체 직원)")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate fromDate,

    @Parameter(description = "입사일 종료 (fromDate와 꼭 함께, 기본값: now()")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate toDate
) {

    // 1. 종료일 관련 검증
    @AssertTrue(message = "종료일만 선택 입력할 수 없습니다.")
    public boolean isFromDatePresentWhenToDate() {
        return toDate == null || fromDate != null;
    }

    @AssertTrue(message = "입사일 시작일은 종료일보다 늦으면 안 된다.")
    public boolean isDateRangeValid() {
        if (fromDate == null || toDate == null) {
            return true;
        }
        return !fromDate.isAfter(toDate);
    }
}
