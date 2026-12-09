package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.entity.BackupStatus;
import com.team3.hrbank.backup.repository.BackupRepository;
import com.team3.hrbank.changelog.repository.ChangeLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BackupService {
    private final BackupRepository backupRepository;
    private final ChangeLogRepository changeLogRepository;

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

        Instant endedAt = latestBackup.get().getEndedAt();

        // 마지막 백업 종료 시간 이후, 직원 변경 이력이 하나라도 존재한다면 true를 반환
        return changeLogRepository.existsByChangedAtAfter(endedAt);
    }
}
