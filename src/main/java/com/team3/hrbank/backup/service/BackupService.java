package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.entity.BackupStatus;
import com.team3.hrbank.backup.repository.BackupRepository;
import com.team3.hrbank.changelog.repository.ChangeLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BackupService {
    private final BackupRepository backupRepository;
    private final ChangeLogRepository changeLogRepository;
    private final BackupHistoryService backupHistoryService;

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

        return backupHistoryService.save(backup);
    }

    // synchronized는 여러 스레드가 동일한 객체의 특정 메서드에 동시에 접근하지 못하도록 제어합니다.
    public synchronized Backup executeBackup(String worker) {

        // 진행 중인 백업이 존재하는지 검증합니다.
        validateNoBackupInProgress();

        // 백업이 필요하지 않다면
        if (!isBackupRequired()) {
            // SKIPPED로 상태를 변경하여 저장합니다
            return saveSkippedBackup(worker);
        }

        // Backup 객체를 생성합니다 (IN_PROGRESS)
        Backup backup = new Backup(worker, Instant.now());

        // IN_PROGRESS 상태의 Backup 객체를 저장합니다.
        return backupHistoryService.save(backup);
    }

    // 진행중인 백업이 존재하는지 확인합니다.
    private void validateNoBackupInProgress() {

        if (backupRepository.existsByStatus(BackupStatus.IN_PROGRESS)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "이미 진행 중인 백업이 있습니다."
            );
        }
    }
}
