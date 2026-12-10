package com.team3.hrbank.changelog.dto.request;

import com.team3.hrbank.changelog.entity.ChangeLogType;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

// 수정 이력 목록 조회 검색 조건 (값이 없으면 그 조건은 검색에서 빠진다)
public record ChangeLogSearchRequest(
    String employeeNumber,
    ChangeLogType type,
    String memo,
    String ipAddress,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime atFrom,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime atTo,
    Long idAfter,
    String cursor,
    Integer size,
    String sortField,
    String sortDirection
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
