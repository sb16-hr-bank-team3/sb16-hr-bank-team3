package com.team3.hrbank.backup.dto;

import com.team3.hrbank.backup.entity.BackupStatus;

import java.time.Instant;

public record BackupDto(
    Long id,
    String worker,
    Instant startedAt,
    Instant endedAt,
    BackupStatus status,
    Long fileId
) {
}
