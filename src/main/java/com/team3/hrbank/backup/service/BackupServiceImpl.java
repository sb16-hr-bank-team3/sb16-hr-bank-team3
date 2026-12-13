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
import org.springframework.dao.TransientDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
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

    // 동기화된 executeBackup에서만 접근하며, 예외 원문이나 직원 데이터는 보관하지 않습니다.
    private PendingFailure pendingFailure;

    private record PendingFailure(Long backupId, Instant failedAt, String reason) {
    }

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

        // 이 인스턴스에서 실패가 확인된 이력만 다음 백업 전에 복구합니다.
        recoverPendingFailure();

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

        // CSV 작성이나 저장에 실패해도 실패 처리 전에 임시 파일을 삭제합니다.
        try (BackupTempFile csv = BackupTempFile.create(backup.getId(), ".csv")) {

            // 전체 직원 데이터를 분할 조회하여 CSV 파일을 생성합니다.
            employeeCsvService.writeCsv(csv.path());

            // CSV 파일을 저장하고 기존 백업 이력을 완료 처리합니다.
            stage = "CSV 저장 및 백업 완료 처리";
            return completeBackup(backup.getId(), csv.path());

        } catch (IOException | RuntimeException e) {

            // 롤백 중 장애가 발생하면 Spring이 최초 예외를 별도로 보관합니다.
            Throwable original = e;
            if (e instanceof TransactionSystemException tx
                && tx.getApplicationException() != null) {
                original = tx.getApplicationException();
            }

            handleBackupFailure(backup.getId(), stage, original);

            IllegalStateException failure = new IllegalStateException(
                "직원 백업에 실패했습니다.",
                original
            );
            if (original != e) {
                failure.addSuppressed(e);
            }
            throw failure;
        }
    }

    // 직원 조회부터 백업 완료 처리까지 발생한 예외를 공통으로 처리합니다.
    private void handleBackupFailure(Long backupId, String stage, Throwable cause) {

        Instant failedAt = Instant.now();

        // 예외 메시지에는 개인정보나 인증 정보가 포함될 수 있으므로
        // 작업 단계와 예외 유형, 프로젝트 코드의 발생 위치만 기록합니다.
        Throwable rootCause = NestedExceptionUtils.getMostSpecificCause(cause);
        String reason = "%s (exception=%s, cause=%s, location=%s)".formatted(
            stage,
            cause.getClass().getName(),
            rootCause.getClass().getName(),
            findFailureLocation(rootCause)
        );

        log.error("직원 백업 실패 (backupId={}, reason={})", backupId, reason);

        PendingFailure failure = new PendingFailure(backupId, failedAt, reason);
        try {
            saveFailureWithRetry(failure, cause);
        } catch (RuntimeException historyError) {
            pendingFailure = failure;
            recordSecondaryError(backupId, cause, historyError);
            log.error("다음 백업 실행 시 실패 이력 복구 필요 (backupId={})", backupId);
        }
    }

    // 원본 스택 트레이스와 파일 경로는 로그에 포함하지 않습니다.
    private String findFailureLocation(Throwable cause) {
        for (StackTraceElement frame : cause.getStackTrace()) {
            if (frame.getClassName().startsWith("com.team3.hrbank.")) {
                return "%s.%s:%d".formatted(
                    frame.getClassName(),
                    frame.getMethodName(),
                    frame.getLineNumber()
                );
            }
        }
        return "unknown";
    }

    private void recoverPendingFailure() {
        if (pendingFailure == null) {
            return;
        }

        try {
            saveFailureWithRetry(pendingFailure, null);
            pendingFailure = null;
        } catch (RuntimeException e) {
            // 복구가 끝나기 전에 새 이력을 생성하거나 복구 대상을 지우지 않습니다.
            log.error("백업 실패 이력 복구 실패 (backupId={})", pendingFailure.backupId());
            throw new IllegalStateException("이전 백업 실패 이력을 복구하지 못했습니다.", e);
        }
    }

    private void saveFailureWithRetry(PendingFailure failure, Throwable cause) {
        try {
            saveFailure(failure, cause);
        } catch (TransientDataAccessException transientError) {
            // 일시적인 DB 오류는 에러 로그를 포함해 한 번 더 시도합니다.
            recordSecondaryError(failure.backupId(), cause, transientError);
            saveFailure(failure, cause);
        }
    }

    private void saveFailure(PendingFailure failure, Throwable cause) {
        try {
            backupHistoryService.fail(
                failure.backupId(),
                failure.failedAt(),
                failure.reason()
            );
        } catch (BackupErrorLogException logError) {
            recordSecondaryError(failure.backupId(), cause, logError);

            // 파일 작성에 실패한 경우에만 새 트랜잭션에서 상태와 종료 시간을 저장합니다.
            backupHistoryService.fail(failure.backupId(), failure.failedAt(), null);
        }
    }

    private void recordSecondaryError(Long backupId, Throwable cause, RuntimeException error) {
        if (cause != null && error != cause) {
            cause.addSuppressed(error);
        }
        log.error(
            "백업 실패 처리 중 오류 (backupId={}, exception={}, cause={})",
            backupId,
            error.getClass().getName(),
            NestedExceptionUtils.getMostSpecificCause(error).getClass().getName()
        );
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
