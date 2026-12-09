package com.team3.hrbank.backup.repository;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.entity.BackupStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BackupRepository extends JpaRepository<Backup, Integer> {
    Optional<Backup> findFirstByStatusOrderByEndedAtDesc(BackupStatus status);
}
