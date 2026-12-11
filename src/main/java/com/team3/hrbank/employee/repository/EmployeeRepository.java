package com.team3.hrbank.employee.repository;

import com.team3.hrbank.employee.entity.Employee;
import com.team3.hrbank.employee.entity.EmployeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmployeeNumber(String employeeNumber);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // 직원 목록 검색: 값이 null인 조건은 통과시키고, 값이 있는 조건만 검사한다
    // 부서는 JOIN FETCH로 같이 가져와 N+1을 막는다
    @Query(
        value = """
            SELECT e FROM Employee e
            JOIN FETCH e.department d
            WHERE (:nameOrEmail IS NULL
                    OR LOCATE(LOWER(:nameOrEmail), LOWER(e.name)) > 0
                    OR LOCATE(LOWER(:nameOrEmail), LOWER(e.email)) > 0)
                    AND (:employeeNumber IS NULL
                        OR LOCATE(LOWER(:employeeNumber), LOWER(e.employeeNumber)) > 0)
                    AND (:departmentName IS NULL
                        OR LOCATE(LOWER(:departmentName), LOWER(d.name)) > 0)
                    AND (:position IS NULL
                        OR LOCATE(LOWER(:position), LOWER(e.position)) > 0)
                    AND (:hireDateFrom IS NULL OR e.hireDate >= :hireDateFrom)
                    AND (:hireDateTo IS NULL OR e.hireDate <= :hireDateTo)
                    AND (:status IS NULL OR e.status = :status)
            """,
        countQuery = """
            SELECT e FROM Employee e
            JOIN FETCH e.department d
            WHERE (:nameOrEmail IS NULL
                    OR LOCATE(LOWER(:nameOrEmail), LOWER(e.name)) > 0
                    OR LOCATE(LOWER(:nameOrEmail), LOWER(e.email)) > 0)
                    AND (:employeeNumber IS NULL
                        OR LOCATE(LOWER(:employeeNumber), LOWER(e.employeeNumber)) > 0)
                    AND (:departmentName IS NULL
                        OR LOCATE(LOWER(:departmentName), LOWER(d.name)) > 0)
                    AND (:position IS NULL
                        OR LOCATE(LOWER(:position), LOWER(e.position)) > 0)
                    AND (:hireDateFrom IS NULL OR e.hireDate >= :hireDateFrom)
                    AND (:hireDateTo IS NULL OR e.hireDate <= :hireDateTo)
                    AND (:status IS NULL OR e.status = :status)
            """
    )
    Page<Employee> search(
        @Param("nameOrEmail") String nameOrEmail,
        @Param("employeeNumber") String employeeNumber,
        @Param("departmentName") String departmentName,
        @Param("position") String position,
        @Param("hireDateFrom") LocalDate hireDateFrom,
        @Param("hireDateTo") LocalDate hireDateTo,
        @Param("status") EmployeeStatus status,
        Pageable pageable
    );
}
