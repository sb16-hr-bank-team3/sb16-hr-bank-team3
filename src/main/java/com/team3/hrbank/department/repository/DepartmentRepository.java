package com.team3.hrbank.department.repository;

import com.team3.hrbank.department.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DepartmentRepository extends JpaRepository<Department, Long>,
    JpaSpecificationExecutor<Department> {

    // 부서 등록 시 이름 중복 조회
    boolean existsByNameIgnoreCase(String name);

    // 부서 수정 시 자기 자신을 제외한 이름 중복 조회
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    // 부서 ID 기반 소속 직원 수 집계 (퇴사자 제외)
    // 직원 Entity 전체를 조회하지 않고 DB에서 직접 COUNT 처리
    @Query("""
        SELECT COUNT(e)
        FROM Employee e
        WHERE e.department.id = :departmentId
            AND e.status <> com.team3.hrbank.employee.entity.EmployeeStatus.RESIGNED
    """)
    long countEmployeesByDepartmentId(@Param("departmentId") Long departmentId);
}
