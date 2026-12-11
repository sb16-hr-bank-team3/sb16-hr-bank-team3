package com.team3.hrbank.department.repository;

import com.team3.hrbank.department.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    // 부서 등록 시 이름 중복 조회
    boolean existsByNameIgnoreCase(String name);

    // 부서 수정 시 자기 자신을 제외한 이름 중복 조회
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
