package com.team3.hrbank.backup.service;

import com.team3.hrbank.file.entity.FileMetadata;

import java.time.Instant;

public interface BackupErrorLogService {

    // 백업 실패 시각과 원인을 로그 파일로 저장하고 파일 정보를 반환합니다.
    FileMetadata save(Long backupId, Instant failedAt, String reason);
}
