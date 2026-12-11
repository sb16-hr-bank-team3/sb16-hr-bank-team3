package com.team3.hrbank.changelog.dto.request;

import io.swagger.v3.oas.annotations.Parameter;
import java.time.Instant;
import org.springframework.format.annotation.DateTimeFormat;

// 수정 이력 목록 조회 검색 조건 (값이 없으면 그 조건은 검색에서 빠진다)
public record ChangeLogSearchRequest(
    @Parameter(description = "대상 직원 사번") String employeeNumber,
    // 프론트의 "전체" 선택은 ALL로 들어오므로 문자열로 받는다
    @Parameter(description = "이력 유형 (CREATED, UPDATED, DELETED)") String type,
    @Parameter(description = "내용") String memo,
    @Parameter(description = "IP 주소") String ipAddress,
    // 프론트가 UTC(Z)로 보내므로 시간대 정보가 남는 Instant로 받는다
    @Parameter(description = "수정 일시(부터)")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant atFrom,
    @Parameter(description = "수정 일시(까지)")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant atTo,
    @Parameter(description = "이전 페이지 마지막 요소 ID") Long idAfter,
    @Parameter(description = "커서 (이전 페이지의 마지막 ID)") String cursor,
    @Parameter(description = "페이지 크기") Integer size,
    @Parameter(description = "정렬 필드 (ipAddress, at)") String sortField,
    @Parameter(description = "정렬 방향 (asc, desc)") String sortDirection
) {

    // 값이 안 들어오면 명세의 기본값을 넣는다
    public ChangeLogSearchRequest {
        if (size == null || size <= 0) {
            size = 10;
        }
        if (sortField == null || sortField.isBlank()) {
            sortField = "at";
        }
        if (sortDirection == null || sortDirection.isBlank()) {
            sortDirection = "desc";
        }
    }
}
