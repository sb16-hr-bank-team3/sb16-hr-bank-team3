package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.repository.BackupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BackupHistoryServiceImpl implements BackupHistoryService {

    private final BackupRepository backupRepository;

    // 백업 이력을 독립적인 트랜잭션으로 저장합니다.
    // 외부 트랜잭션이 롤백되더라도 백업 이력을 유지합니다.
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Backup save(Backup backup) {
        return backupRepository.save(backup);
    }
}
