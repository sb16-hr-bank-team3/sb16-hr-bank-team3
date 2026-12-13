package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.entity.BackupStatus;
import com.team3.hrbank.backup.repository.BackupRepository;
import com.team3.hrbank.file.entity.FileMetadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class BackupHistoryServiceImpl implements BackupHistoryService {

    private final BackupRepository backupRepository;
    private final BackupErrorLogService backupErrorLogService;

    // 백업 이력을 독립적인 트랜잭션으로 저장합니다.
    // 외부 트랜잭션이 롤백되더라도 백업 이력을 유지합니다.
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Backup save(Backup backup) {
        return backupRepository.save(backup);
    }

    // CSV 저장과 분리된 트랜잭션에서 에러 로그와 실패 이력을 함께 저장합니다.
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fail(Long backupId, Instant failedAt, String reason) {

        Backup backup = backupRepository.findById(backupId).orElse(null);

        // 이전 커밋이 이미 반영된 경우 로그를 다시 만들거나 결과를 덮어쓰지 않습니다.
        if (backup == null || backup.getStatus() != BackupStatus.IN_PROGRESS) {
            log.warn("실패 처리할 진행 중 백업이 없습니다 (backupId={})", backupId);
            return;
        }

        // 이력 변경이 롤백되면 FileService가 저장한 로그 파일도 정리됩니다.
        FileMetadata errorLog = reason == null
            ? null
            : backupErrorLogService.save(backupId, failedAt, reason);

        backup.fail(errorLog, failedAt);
    }
}
