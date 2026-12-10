package com.team3.hrbank.employee.repository;

import com.team3.hrbank.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmployeeNumber(String employeeNumber);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
