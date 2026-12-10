package com.team3.hrbank.backup.repository;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.entity.BackupStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BackupRepository extends
    JpaRepository<Backup, Long>,
    // 이 인터페이스를 상속하면,
    // 동적으로 생성한 검색 조건을 이용하여 데이터를 조회할 수 있습니다.
    JpaSpecificationExecutor<Backup> {

    // 가장 최근에 완료된 백업 이력을 조회합니다.
    Optional<Backup> findFirstByStatusOrderByEndedAtDesc(
        BackupStatus status
    );

    // 특정 상태의 백업 이력이 존재하는지 확인합니다.
    boolean existsByStatus(BackupStatus status);
}
