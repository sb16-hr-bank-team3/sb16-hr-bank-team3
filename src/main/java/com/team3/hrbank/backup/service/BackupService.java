package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.entity.Backup;

// 백업 서비스가 외부에 제공하는 기능을 정의합니다.
public interface BackupService {

    // 데이터 백업을 실행하고 백업 이력을 반환합니다.
    Backup executeBackup(String worker);
}
