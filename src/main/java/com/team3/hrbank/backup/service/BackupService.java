package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.entity.BackupStatus;
import com.team3.hrbank.backup.repository.BackupRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BackupService {
    private final BackupRepository backupRepository;

    private Optional<Backup> findLatestCompletedBackup() {
        return backupRepository
            .findFirstByStatusOrderByEndedAtDesc(
                BackupStatus.COMPLETED
            );
    }

    private boolean isBackupRequired() {

        Optional<Backup> latestBackup = findLatestCompletedBackup();

        if (latestBackup.isEmpty()) {
            return true;
        }

        // 마지막 백업 이후 직원 데이터 변경 여부 확인
        // 추후 구현

        return false;
    }
}
