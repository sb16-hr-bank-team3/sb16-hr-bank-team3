package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.entity.BackupStatus;
import com.team3.hrbank.backup.repository.BackupRepository;
import com.team3.hrbank.changelog.repository.ChangeLogRepository;
import com.team3.hrbank.file.entity.FileMetadata;
import com.team3.hrbank.file.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BackupServiceImpl implements BackupService {

    private final BackupRepository backupRepository;
    private final ChangeLogRepository changeLogRepository;
    private final BackupHistoryService backupHistoryService;
    private final EmployeeCsvService employeeCsvService;
    private final FileService fileService;
    private final PlatformTransactionManager transactionManager;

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

        // 마지막으로 완료된 백업의 시작 시간을 조회합니다.
        Instant startedAt = latestBackup.get().getStartedAt();

        // 백업 도중 발생한 직원 변경 이력도
        // 다음 백업 대상에 포함하도록 시작 시간을 기준으로 조회합니다.
        return changeLogRepository.existsByCreatedAtAfter(
            LocalDateTime.ofInstant(startedAt, ZoneId.systemDefault())
        );
    }

    // 백업이 필요하지 않은 경우 SKIPPED 상태로 이력을 저장합니다.
    private Backup saveSkippedBackup(String worker) {

        Backup backup = new Backup(worker, Instant.now());

        backup.skip(Instant.now());

        return backupHistoryService.save(backup);
    }

    // 데이터 백업을 실행합니다.
    // synchronized를 통해 동일한 인스턴스에서 동시 실행을 제한합니다.
    @Override
    public synchronized Backup executeBackup(String worker) {

        // 이미 진행 중인 백업이 존재하는지 검증합니다.
        validateNoBackupInProgress();

        // 직원 데이터의 변경 사항이 없다면 백업을 건너뜁니다.
        if (!isBackupRequired()) {
            return saveSkippedBackup(worker);
        }

        // IN_PROGRESS 상태의 백업 이력을 먼저 저장합니다.
        Backup backup = backupHistoryService.save(
            new Backup(worker, Instant.now())
        );

        // 실패 시 원인을 구분할 수 있도록 현재 작업 단계를 기록합니다.
        String stage = "직원 조회 및 CSV 생성";
        Path csv = null;

        try {

            // 전체 직원 데이터를 분할 조회하여 CSV 파일을 생성합니다.
            csv = employeeCsvService.createCsvFile();

            // CSV 파일을 저장하고 기존 백업 이력을 완료 처리합니다.
            stage = "CSV 저장 및 백업 완료 처리";
            return completeBackup(backup.getId(), csv);

        } catch (IOException | RuntimeException e) {

            handleBackupFailure(backup, stage, e);

            throw new IllegalStateException(
                "직원 백업에 실패했습니다.",
                e
            );

        } finally {

            // 백업 성공 여부와 관계없이 임시 CSV 파일을 삭제합니다.
            if (csv != null) {

                try {
                    Files.deleteIfExists(csv);

                } catch (IOException | SecurityException e) {

                    // 임시 파일 삭제 실패가 기존 백업 결과에
                    // 영향을 주지 않도록 로그를 기록합니다.
                    log.warn(
                        "임시 CSV 삭제 실패 (backupId={}, exception={})",
                        backup.getId(),
                        e.getClass().getName()
                    );
                }
            }
        }
    }

    // 직원 조회부터 백업 완료 처리까지 발생한 예외를 공통으로 처리합니다.
    private void handleBackupFailure(Backup backup, String stage, Exception cause) {

        Instant failedAt = Instant.now();

        // 예외 메시지에는 개인정보나 인증 정보가 포함될 수 있으므로
        // 작업 단계와 예외 유형만 기록합니다.
        Throwable rootCause = NestedExceptionUtils.getMostSpecificCause(cause);
        String reason = "%s (exception=%s, cause=%s)".formatted(
            stage,
            cause.getClass().getName(),
            rootCause.getClass().getName()
        );

        log.error("직원 백업 실패 (backupId={}, reason={})", backup.getId(), reason);

        try {
            backup.fail(null, failedAt);
            backupHistoryService.save(backup);

        } catch (RuntimeException historyError) {

            // 이력 저장 실패가 최초 백업 예외를 덮어쓰지 않도록 합니다.
            cause.addSuppressed(historyError);
            log.error(
                "백업 실패 이력 저장 실패 (backupId={}, exception={})",
                backup.getId(),
                historyError.getClass().getName()
            );
        }
    }

    // CSV 파일 저장과 백업 완료 처리를 하나의 트랜잭션으로 수행합니다.
    private Backup completeBackup(Long backupId, Path csv) {

        // 독립적인 트랜잭션을 생성합니다.
        TransactionTemplate tx =
            new TransactionTemplate(transactionManager);

        tx.setPropagationBehavior(
            TransactionDefinition.PROPAGATION_REQUIRES_NEW
        );

        return tx.execute(status -> {

            // 최초에 등록했던 IN_PROGRESS 상태의 백업 이력을 조회합니다.
            Backup backup = backupRepository.findById(backupId)
                .orElseThrow();

            // 파일 서비스를 통해 실제 CSV 파일과 메타데이터를 저장합니다.
            FileMetadata file = fileService.save(
                csv,
                "employees-" + backupId + ".csv",
                "text/csv"
            );

            // 기존 백업 이력에 완료 상태, 파일 정보, 종료 시간을 반영합니다.
            backup.complete(file, Instant.now());

            // JPA의 변경 감지를 통해 수정 사항이 DB에 반영됩니다.
            return backup;
        });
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
