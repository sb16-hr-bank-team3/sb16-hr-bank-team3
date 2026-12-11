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
public class BackupServiceImpl implements BackupService {

    private final BackupRepository backupRepository;
    private final ChangeLogRepository changeLogRepository;
    private final BackupHistoryService backupHistoryService;

    // 가장 최근에 완료된 백업 이력을 조회합니다.
    private Optional<Backup> findLatestCompletedBackup() {
        return backupRepository
            .findFirstByStatusOrderByEndedAtDesc(
                BackupStatus.COMPLETED
            );
    }

    // 직원 데이터의 변경 여부를 기준으로 백업 필요성을 판단합니다.
    private boolean isBackupRequired() {

        Optional<Backup> latestBackup = findLatestCompletedBackup();

        // 완료된 백업이 없다면 최초 백업을 진행합니다.
        if (latestBackup.isEmpty()) {
            return true;
        }

        Instant endedAt = latestBackup.get().getEndedAt();

        // 마지막 백업 종료 이후 직원 변경 이력이 존재하는지 확인합니다.
        return changeLogRepository.existsByCreatedAtAfter(
            LocalDateTime.ofInstant(endedAt, ZoneId.systemDefault())
        );
    }

    // 백업이 필요하지 않은 경우 SKIPPED 상태로 이력을 저장합니다.
    private Backup saveSkippedBackup(String worker) {

        Backup backup = new Backup(worker, Instant.now());

        backup.skip(Instant.now());

        return backupHistoryService.save(backup);
    }

    // BackupService 인터페이스에 선언된 메서드를 구현합니다.
    // synchronized를 통해 동일한 인스턴스에서 동시 실행을 제한합니다.
    @Override
    public synchronized Backup executeBackup(String worker) {

        // 진행 중인 백업이 존재하는지 검증합니다.
        validateNoBackupInProgress();

        // 백업이 필요하지 않으면 건너뜁니다.
        if (!isBackupRequired()) {
            return saveSkippedBackup(worker);
        }

        // IN_PROGRESS 상태의 백업 객체를 생성합니다.
        Backup backup = new Backup(worker, Instant.now());

        // 백업 진행 이력을 저장합니다.
        return backupHistoryService.save(backup);
    }

    // 이미 진행 중인 백업이 존재하는지 검증합니다.
    private void validateNoBackupInProgress() {

        if (backupRepository.existsByStatus(BackupStatus.IN_PROGRESS)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "이미 진행 중인 백업이 있습니다."
            );
        }
    }
}
