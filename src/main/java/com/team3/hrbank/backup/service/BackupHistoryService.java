package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.entity.Backup;

// 백업 이력 관리 서비스의 기능을 정의합니다.
public interface BackupHistoryService {

    // 백업 이력을 저장하고 저장된 엔티티를 반환합니다.
    Backup save(Backup backup);
}
