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

    // 마지막으로 조회한 직원 ID보다 큰 ID를 가진 직원들을 조회합니다.
    // ID 오름차순으로 정렬하여 다음 조회에서 중복이나 누락을 방지합니다.
    // Pageable을 사용하여 한 번에 조회할 데이터 개수를 제한합니다.
    // EntityGraph를 사용하여 부서 정보를 함께 조회하고 N+1 문제를 방지합니다.
    @EntityGraph(attributePaths = "department")
    List<Employee> findAllByIdGreaterThanOrderByIdAsc(
        Long lastId,
        Pageable pageable
    );
}
