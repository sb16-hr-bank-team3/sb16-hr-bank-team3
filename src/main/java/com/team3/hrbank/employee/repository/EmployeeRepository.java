package com.team3.hrbank.employee.repository;

import com.team3.hrbank.employee.entity.Employee;
import com.team3.hrbank.employee.entity.EmployeeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmployeeNumber(String employeeNumber);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    long countByStatusInAndHireDateBetween(
      Collection<EmployeeStatus> statuses,
      LocalDate fromDate,
      LocalDate toDate
    );

    // 직원 삭제 (JPQL로 DB에서 바로 삭제)
    // 수정 이력의 employee_id는 DB 설정(ON DELETE SET NULL)으로 NULL이 된다
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Employee e WHERE e.id = :id")
    void deleteEmployeeById(@Param("id") Long id);

    // 직원 목록 검색: 값이 null인 조건은 통과시키고, 값이 있는 조건만 검사한다
    // 부서는 JOIN FETCH로 같이 가져와 N+1을 막는다
    @Query(value = """
        SELECT e FROM Employee e
        JOIN FETCH e.department d
        WHERE (CAST(:nameOrEmail AS String) IS NULL
               OR LOCATE(LOWER(CAST(:nameOrEmail AS String)), LOWER(e.name)) > 0
               OR LOCATE(LOWER(CAST(:nameOrEmail AS String)), LOWER(e.email)) > 0)
          AND (CAST(:employeeNumber AS String) IS NULL
               OR LOCATE(LOWER(CAST(:employeeNumber AS String)), LOWER(e.employeeNumber)) > 0)
          AND (CAST(:departmentName AS String) IS NULL
               OR LOCATE(LOWER(CAST(:departmentName AS String)), LOWER(d.name)) > 0)
          AND (CAST(:position AS String) IS NULL
               OR LOCATE(LOWER(CAST(:position AS String)), LOWER(e.position)) > 0)
          AND e.hireDate BETWEEN :hireDateFrom AND :hireDateTo
          AND e.status IN :statuses
        """,
        countQuery = """
        SELECT COUNT(e) FROM Employee e
        JOIN e.department d
        WHERE (CAST(:nameOrEmail AS String) IS NULL
               OR LOCATE(LOWER(CAST(:nameOrEmail AS String)), LOWER(e.name)) > 0
               OR LOCATE(LOWER(CAST(:nameOrEmail AS String)), LOWER(e.email)) > 0)
          AND (CAST(:employeeNumber AS String) IS NULL
               OR LOCATE(LOWER(CAST(:employeeNumber AS String)), LOWER(e.employeeNumber)) > 0)
          AND (CAST(:departmentName AS String) IS NULL
               OR LOCATE(LOWER(CAST(:departmentName AS String)), LOWER(d.name)) > 0)
          AND (CAST(:position AS String) IS NULL
               OR LOCATE(LOWER(CAST(:position AS String)), LOWER(e.position)) > 0)
          AND e.hireDate BETWEEN :hireDateFrom AND :hireDateTo
          AND e.status IN :statuses
        """)
    Page<Employee> search(
        @Param("nameOrEmail") String nameOrEmail,
        @Param("employeeNumber") String employeeNumber,
        @Param("departmentName") String departmentName,
        @Param("position") String position,
        @Param("hireDateFrom") LocalDate hireDateFrom,
        @Param("hireDateTo") LocalDate hireDateTo,
        @Param("statuses") Collection<EmployeeStatus> statuses,
        Pageable pageable
    );

    @Query("""
           SELECT new com.team3.hrbank.employee.repository.EmployeeGroupCount(d.name, COUNT(e))
           FROM Employee e
           JOIN e.department d
           WHERE e.status = :status
           GROUP BY d.name
           ORDER BY COUNT(e) DESC, d.name ASC
           """)
    List<EmployeeGroupCount> countByDepartment(@Param("status") EmployeeStatus status);

    @Query("""
            SELECT new com.team3.hrbank.employee.repository.EmployeeGroupCount(e.position, COUNT(e))
            FROM Employee e
            WHERE e.status = :status
            GROUP BY e.position
            ORDER BY COUNT(e) DESC, e.position ASC
            """)
    List<EmployeeGroupCount> countByPosition(@Param("status") EmployeeStatus status);
}
