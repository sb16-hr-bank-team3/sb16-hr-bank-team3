package com.team3.hrbank.employee.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record EmployeeTrendRequest(

    @Parameter(description = "시작 일자 (기본값: 종료 일자로부터 unit 기준 12개 이전)")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate from,

    @Parameter(description = "종료 일자 (기본값: 오늘)")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate to,

    @Parameter(description = "시간 단위 (day, week, month, quarter, year, 기본값: month)")
    @Pattern(regexp = "day|week|month|quarter|year",
        message = "시간 단위(day, week, month, quarter, year)가 아닙니다.")
    @Schema(defaultValue = DEFAULT_UNIT)
    String unit

) {

    // 기본값을 상수로 관리
    public static final String DEFAULT_UNIT = "month";

    // 기본값 설정
    public EmployeeTrendRequest {
        if (unit == null || unit.isBlank()) {
            unit = DEFAULT_UNIT;
        }
    }

    // 기간 검증
    @AssertTrue(message = "시작 일자는 종료 일자보다 늦을 수 없습니다.")
    public boolean isDateRangeValid() {
        if (from == null || to == null) {
            return true;
        }
        return !from.isAfter(to);
    }
}
