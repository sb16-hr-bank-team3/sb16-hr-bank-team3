package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.entity.Backup;

import java.time.Instant;

// 백업 이력 관리 서비스의 기능을 정의합니다.
public interface BackupHistoryService {

    // 백업 이력을 저장하고 저장된 엔티티를 반환합니다.
    Backup save(Backup backup);

    // 최초 등록한 이력에 실패 결과를 반영합니다.
    // 로그 저장에 실패해 재시도하는 경우 reason은 null입니다.
    void fail(Long backupId, Instant failedAt, String reason);
}
