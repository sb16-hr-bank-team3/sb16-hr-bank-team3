package com.team3.hrbank.employee.service;

import com.team3.hrbank.department.entity.Department;
import com.team3.hrbank.department.repository.DepartmentRepository;
import com.team3.hrbank.employee.dto.request.EmployeeCreateRequest;
import com.team3.hrbank.employee.dto.request.EmployeeSearchRequest;
import com.team3.hrbank.employee.dto.request.EmployeeUpdateRequest;
import com.team3.hrbank.employee.dto.response.EmployeeDto;
import com.team3.hrbank.employee.entity.Employee;
import com.team3.hrbank.employee.mapper.EmployeeMapper;
import com.team3.hrbank.employee.repository.EmployeeRepository;
import com.team3.hrbank.global.dto.CursorPageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;
    // 정렬 가능한 필드 하나로 묶기 (API 문서 기준)
    private static final Set<String> SORT_FIELDS = Set.of("name", "employeeNumber", "hireDate");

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
    public CursorPageResponse<EmployeeDto> findAll(EmployeeSearchRequest request) {
        // 0. 입사일 범위 검증: 시작일이 종료일보다 늦으면 잘못된 요청 (← 새로 추가)
        if (request.hireDateFrom() != null && request.hireDateTo() != null
            && request.hireDateFrom().isAfter(request.hireDateTo())) {
            throw new IllegalArgumentException("입사일 시작일은 종료일보다 늦을 수 없습니다.");
        }

        // 1. 정렬 기준 만들기
        Sort sort = createSort(request.sortField(), request.sortDirection());
        Pageable pageable = PageRequest.of(0, request.size(), sort);

        // 2. 검색 조건으로 조회하기
        Page<Employee> page = employeeRepository.search(
            emptyToNull(request.nameOrEmail()),
            emptyToNull(request.employeeNumber()),
            emptyToNull(request.departmentName()),
            emptyToNull(request.position()),
            request.hireDateFrom(),
            request.hireDateTo(),
            request.status(),
            pageable
        );

        // 3. dto 변환
        List<EmployeeDto> content = page.getContent().stream()
            .map(employeeMapper::toDto)
            .toList();

        return new CursorPageResponse<>(
            content,                    //직원 목록
            null,                       //nextCursor 자리
            null,                       //nextIdAfter 자리
            request.size(),             //페이지 크기
            page.getTotalElements(),    //조건에 맞는 전체 인원
            page.hasNext()              //다음 페이지 여부
        );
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

    // 정렬 기준 생성하기
    private Sort createSort(String sortField, String sortDirection) {
        if (!SORT_FIELDS.contains(sortField)) {
            throw new IllegalArgumentException("지원하지 않는 정렬 기준입니다: " + sortField);
        }
        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        return Sort.by(direction, sortField).and(Sort.by(direction, "id"));
    }

    // 빈 값은 null로
    private String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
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
