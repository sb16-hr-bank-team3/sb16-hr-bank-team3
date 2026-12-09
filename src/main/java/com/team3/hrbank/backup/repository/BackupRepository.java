package com.team3.hrbank.backup.repository;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.entity.BackupStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BackupRepository extends JpaRepository<Backup, Long> {
    // 특정 상태를 가진 백업 이력 중, 종료 시간이 가장 최근인 백업 하나를 조회
    Optional<Backup> findFirstByStatusOrderByEndedAtDesc(BackupStatus status);
}
