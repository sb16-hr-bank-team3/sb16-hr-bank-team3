package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.entity.BackupStatus;
import com.team3.hrbank.backup.repository.BackupRepository;
import com.team3.hrbank.changelog.repository.ChangeLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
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
        // return changeLogRepository.existsByChangedAtAfter(endedAt);
        return changeLogRepository.existsByCreatedAtAfter(
            LocalDateTime.ofInstant(endedAt, ZoneId.systemDefault())
        );
    }

    private Backup saveSkippedBackup(String worker) {
        // Backup 객체 생성 (IN_PROGRESS)
        Backup backup = new Backup(worker, Instant.now());

        // skip()을 호출하여 SKIPPED로 상태 변경
        backup.skip(Instant.now());

        return backupRepository.save(backup);
    }

    public Backup executeBackup(String worker) {

        // 백업이 필요하지 않다면
        if (!isBackupRequired()) {
            // SKIPPED로 상태롤 변경하여 저장합니다
            return saveSkippedBackup(worker);
        }

        // Backup 객체를 생성합니다 (IN_PROGRESS)
        Backup backup = new Backup(worker, Instant.now());

        // IN_PROGRESS 상태의 Backup 객체를 저장합니다.
        return backupRepository.save(backup);
    }
}
