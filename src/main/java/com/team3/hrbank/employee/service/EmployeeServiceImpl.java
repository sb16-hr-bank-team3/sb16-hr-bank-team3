package com.team3.hrbank.employee.service;

import com.team3.hrbank.department.entity.Department;
import com.team3.hrbank.department.repository.DepartmentRepository;
import com.team3.hrbank.employee.dto.request.EmployeeCreateRequest;
import com.team3.hrbank.employee.dto.request.EmployeeUpdateRequest;
import com.team3.hrbank.employee.dto.response.EmployeeDto;
import com.team3.hrbank.employee.entity.Employee;
import com.team3.hrbank.employee.mapper.EmployeeMapper;
import com.team3.hrbank.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;

    @Override
    @Transactional
    public EmployeeDto create(EmployeeCreateRequest request, MultipartFile profile) {
        // 1. 이메일 중복 확인(대소문자 구분 X)
        if (employeeRepository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
        }

        // 2. 부서 조회
        Department department = departmentRepository.findById(request.departmentId())
            .orElseThrow(() -> new NoSuchElementException("부서를 찾을 수 없습니다."));

        // 3. 직원 저장
        Employee employee = new Employee(
            request.name(),
            request.email(),
            generateEmployeeNumber(request.hireDate()),
            request.position(),
            request.hireDate(),
            department,
            null // 일단 null로 둔다 (#68과 연동)
        );

        return employeeMapper.toDto(employeeRepository.save(employee));
    }

    @Override
    public EmployeeDto findById(Long id) {
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("직원을 찾을 수 없습니다."));
        return employeeMapper.toDto(employee);
    }

    @Override
    @Transactional
    public EmployeeDto update(Long id, EmployeeUpdateRequest request, MultipartFile profile) {
        // 1. 직원 존재 여부 검증
        Employee employee = employeeRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("직원을 찾을 수 없습니다."));
        // 2. 부서 존재 여부 검증
        Department department = departmentRepository.findById(request.departmentId())
            .orElseThrow(() -> new NoSuchElementException("부서를 찾을 수 없습니다."));
        // 3. 본인 제외 이메일 중복 검증
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new IllegalArgumentException("이미 사용 중인 이메일 입니다.");
        }

        employee.update(
            request.name(),
            request.email(),
            department,
            request.position(),
            request.hireDate(),
            request.status()
        );

        return employeeMapper.toDto(employee);
    }

    // 사원 번호 생성 메서드 (EMP-입사연도-일련번호, 중복 체크)
    private String generateEmployeeNumber(LocalDate hireDate) {
        String employeeNumber;
        do {
            employeeNumber = "EMP-" + hireDate.getYear() + "-" + System.nanoTime();
        } while (employeeRepository.existsByEmployeeNumber(employeeNumber));
        return employeeNumber;
    }
}
