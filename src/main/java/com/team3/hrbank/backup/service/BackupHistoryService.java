package com.team3.hrbank.backup.service;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.repository.BackupRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BackupHistoryService {

    private final BackupRepository backupRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Backup save(Backup backup) {
        return backupRepository.save(backup);
    }
}
