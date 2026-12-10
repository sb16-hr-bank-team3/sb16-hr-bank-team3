package com.team3.hrbank.backup.repository;

import com.team3.hrbank.backup.entity.Backup;
import com.team3.hrbank.backup.entity.BackupStatus;
import com.team3.hrbank.employee.entity.Employee;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BackupRepository extends JpaRepository<Backup, Long> {
    // 특정 상태를 가진 백업 이력 중, 종료 시간이 가장 최근인 백업 하나를 조회
    Optional<Backup> findFirstByStatusOrderByEndedAtDesc(BackupStatus status);

    // 전달받은 시간 이후에 직원 변경 이력이 하나라도 존재하면 true를 반환
    // boolean existsByCreatedAtAfter(Instant changedAt);

    // 특정 상태 (IN_PROGRESS, COMPLETED, SKIPPED, FAILED)
    boolean existsByStatus(BackupStatus status);

    // 부서와 프로필 이미지 정보를 함께 조회하여
    // 지연 로딩 문제 및 N+1 문제를 방지합니다.
    @EntityGraph(attributePaths = {"department", "profileImage"})
    List<Employee> findAllByIdGreaterThanOrderByIdAsc(
        Long lastId,
        Pageable pageable
    );
}
