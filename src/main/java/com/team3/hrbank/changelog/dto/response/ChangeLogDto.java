package com.team3.hrbank.changelog.dto.response;

import com.team3.hrbank.changelog.entity.ChangeLogType;
import java.time.LocalDateTime;

// 수정 이력 목록의 한 줄 응답
public record ChangeLogDto(
    Long id,
    ChangeLogType type,
    String employeeNumber,
    String memo,
    String ipAddress,
    LocalDateTime at
) {
}
