package com.team3.hrbank.backup.repository;

import com.team3.hrbank.employee.entity.Employee;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface BackupEmployeeRepository
    extends Repository<Employee, Long> {

    // CSV 백업을 위해 직원 데이터를 ID 오름차순으로 분할 조회합니다.
    // 부서와 프로필 이미지를 함께 조회하여 N+1 문제를 방지합니다.
    @EntityGraph(attributePaths = {"department", "profileImage"})
    List<Employee> findAllByIdGreaterThanOrderByIdAsc(
        Long lastId,
        Pageable pageable
    );
}
