package com.team3.hrbank.changelog.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import java.time.Instant;
import org.springframework.format.annotation.DateTimeFormat;

// 수정 이력 건수 조회 기간 (값이 없으면 최근 7일로 센다)
public record ChangeLogCountRequest(
    // 목록 조회와 같이 프론트가 UTC(Z)로 보내므로 Instant로 받는다
    @Parameter(description = "시작 일시 (기본값: 종료 일시 기준 7일 전)")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant fromDate,
    @Parameter(description = "종료 일시 (기본값: 현재)")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant toDate
) {
}
