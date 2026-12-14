package com.team3.hrbank.department.service;

import com.team3.hrbank.department.dto.request.DepartmentCreateRequest;
import com.team3.hrbank.department.dto.request.DepartmentUpdateRequest;
import com.team3.hrbank.department.dto.request.DepartmentSearchRequest;
import com.team3.hrbank.department.dto.response.DepartmentDto;
import com.team3.hrbank.department.entity.Department;
import com.team3.hrbank.department.mapper.DepartmentMapper;
import com.team3.hrbank.department.repository.DepartmentRepository;
import com.team3.hrbank.global.dto.CursorPageResponse;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;

import lombok.RequiredArgsConstructor;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentServiceImpl implements DepartmentService {

    // 부서 이름 중복 예외 처리 상수
    private static final String UNIQUE_VIOLATION_CODE = "23505";
    private static final String DEPARTMENT_NAME_CONSTRAINT = "uk_departments_name";
    private static final String DEPARTMENT_NAME_CI_CONSTRAINT = "uk_departments_name_ci";
    private static final String DUPLICATE_NAME_MESSAGE = "이미 존재하는 부서 이름입니다.";

    private static final String DEPARTMENT_NOT_FOUND = "존재하지 않는 부서입니다.";
    private static final String DEPARTMENT_IN_USE = "소속 직원이 있는 부서는 삭제할 수 없습니다.";
    private static final String FOREIGN_KEY_VIOLATION_CODE = "23503";
    // PostgreSQL 18부터 ON DELETE RESTRICT 위반 시 반환되는 SQLState
    private static final String RESTRICT_VIOLATION_CODE = "23001";
    private static final String EMPLOYEE_DEPARTMENT_FK = "fk_employees_department";


    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final DepartmentPagination departmentPagination;
    private final DepartmentEmployeeCount departmentEmployeeCount;

    @Override
    @Transactional
    public DepartmentDto create(DepartmentCreateRequest request) {

        // 1. 부서 이름 앞뒤 공백 제거
        String name = validateDepartmentName(request.name());

        // 2. 부서 이름 중복 검증 (대소문자 구분 없이)
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException(DUPLICATE_NAME_MESSAGE);
        }

        // 3. 정규화된 Request DTO 생성 및 Entity 변환
        DepartmentCreateRequest normalizedRequest = new DepartmentCreateRequest(
            name,
            request.description(),
            request.establishedDate()
        );

        Department department = departmentMapper.toEntity(normalizedRequest);

        // 4. 부서 데이터 저장 및 동시 요청에 대한 중복 예외 처리
        Department savedDepartment;

        try {
            savedDepartment = departmentRepository.saveAndFlush(department);
        } catch (DataIntegrityViolationException e) {

            // 부서 이름 UNIQUE 위반 시 기존 중복 검증과 동일한 예외 반환
            if (isDuplicateDepartmentName(e)) {
                throw new IllegalArgumentException(
                    DUPLICATE_NAME_MESSAGE, e
                );
            }

            // 부서 이름 중복과 관계없는 예외는 그대로 전달
            throw e;
        }

        // 5. Response DTO 변환 및 반환
        // 신규 부서는 소속 직원이 없으므로 직원 수를 0으로 반환
        return departmentMapper.toDto(savedDepartment, 0L);
    }

    @Override
    @Transactional
    public DepartmentDto update(
        Long id,
        DepartmentUpdateRequest request
    ) {

        // 1. 수정 대상 부서 조회 및 존재 여부 검증
        Department department = departmentRepository.findById(id)
            .orElseThrow(() ->
                new NoSuchElementException(DEPARTMENT_NOT_FOUND)
            );

        // 2. 부서 이름 변경 여부 및 중복 검증
        if (request.name() != null) {

            String name = validateDepartmentName(request.name());

            // 이름이 변경된 경우 자기 자신을 제외한 중복 검증
            if (!name.equals(department.getName())
                && departmentRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {

                throw new IllegalArgumentException(DUPLICATE_NAME_MESSAGE);
            }
        }

        // 3. Mapper를 활용한 부서 정보 부분 수정
        departmentMapper.updateEntity(request, department);

        // 4. 변경 감지 및 동시 요청에 대한 중복 예외 처리
        try {
            departmentRepository.flush();
        } catch (DataIntegrityViolationException e) {

            // 부서 이름 UNIQUE 위반 시 기존 중복 검증과 동일한 예외 반환
            if (isDuplicateDepartmentName(e)) {
                throw new IllegalArgumentException(
                    DUPLICATE_NAME_MESSAGE, e
                );
            }

            // 부서 이름 중복과 관계없는 예외는 그대로 전달
            throw e;
        }

        // 5. 해당 부서의 소속 직원 수 조회
        long employeeCount =
            departmentRepository.countEmployeesByDepartmentId(id);

        // 6. Response DTO 변환 및 반환
        return departmentMapper.toDto(department, employeeCount);
    }

    @Override
    public DepartmentDto findById(Long id) {

        // 1. 조회 대상 부서 조회 및 존재 여부 검증
        Department department = departmentRepository.findById(id)
            .orElseThrow(() ->
                new NoSuchElementException(DEPARTMENT_NOT_FOUND)
            );

        // 2. 해당 부서의 소속 직원 수 조회 (퇴사자 제외)
        long employeeCount =
            departmentRepository.countEmployeesByDepartmentId(id);

        // 3. Response DTO 변환 및 반환
        return departmentMapper.toDto(department, employeeCount);
    }

    @Override
    public CursorPageResponse<DepartmentDto> findAll(DepartmentSearchRequest request) {

        // 1. 검색, 정렬 및 커서 기반 부서 목록 조회
        DepartmentPageResult page =
            departmentPagination.findPage(request);

        // 2. 현재 페이지에 포함된 부서의 소속 직원 수 일괄 집계
        Map<Long, Long> employeeCounts =
            departmentEmployeeCount.countByDepartments(page.content());

        // 3. 조회된 부서와 직원 수를 응답 DTO로 변환
        List<DepartmentDto> content = page.content().stream()
            .map(department -> departmentMapper.toDto(
                department,
                employeeCounts.get(department.getId())
            ))
            .toList();

        // 4. 최종 커서 페이지 응답 반환
        return new CursorPageResponse<>(
            content,
            page.nextCursor(),
            page.nextIdAfter(),
            page.size(),
            page.totalElements(),
            page.hasNext()
        );
    }

    @Override
    @Transactional
    public void delete(Long id) {

        // 1. 삭제 대상 부서 존재 여부 확인
        if (!departmentRepository.existsById(id)) {
            throw new NoSuchElementException(DEPARTMENT_NOT_FOUND);
        }

        // 2. 소속 직원 존재 여부 확인 (퇴사자 포함)
        if (departmentRepository.existsEmployeesByDepartmentId(id)) {
            throw new IllegalArgumentException(DEPARTMENT_IN_USE);
        }

        // 3. 부서 삭제 및 실제 삭제 건수 확인
        try {
            // 사전 검증 이후 다른 요청이 먼저 삭제한 경우
            if (departmentRepository.deleteDepartmentById(id) == 0) {
                throw new NoSuchElementException(DEPARTMENT_NOT_FOUND);
            }
        } catch (DataIntegrityViolationException e) {
            // 사전 검증 이후 직원이 배정된 경우
            if (isEmployeeDepartmentViolation(e)) {
                throw new IllegalArgumentException(DEPARTMENT_IN_USE, e);
            }
            throw e;
        }
    }

    private String validateDepartmentName(String rawName) {
        String name = rawName.trim();
        if (name.codePoints().allMatch(c -> Character.isWhitespace(c)
            || Character.isSpaceChar(c) || Character.getType(c) == Character.FORMAT)) {
            throw new IllegalArgumentException("부서 이름은 필수입니다.");
        }
        return name;
    }

    private boolean isDuplicateDepartmentName(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation
                && UNIQUE_VIOLATION_CODE.equals(violation.getSQLState())) {
                String constraint = violation.getConstraintName();
                if (DEPARTMENT_NAME_CONSTRAINT.equalsIgnoreCase(constraint)
                    || DEPARTMENT_NAME_CI_CONSTRAINT.equalsIgnoreCase(constraint)) {
                    return true;
                }
            }

            // H2는 제약조건 이름 뒤에 인덱스 정보까지 포함한다.
            if (cause instanceof SQLException sql && UNIQUE_VIOLATION_CODE.equals(sql.getSQLState())
                && sql.getClass().getName().startsWith("org.h2.") && sql.getMessage() != null) {
                String message = sql.getMessage().toUpperCase(Locale.ROOT);
                return message.contains("\"PUBLIC.UK_DEPARTMENTS_NAME INDEX ")
                    || message.contains("\"PUBLIC.UK_DEPARTMENTS_NAME_CI ON ");
            }
        }
        return false;
    }

    // 기존 FK 위반 및 PostgreSQL 18의 RESTRICT 위반 여부 확인
    private boolean isForeignKeyViolation(String sqlState) {
        return FOREIGN_KEY_VIOLATION_CODE.equals(sqlState)
            || RESTRICT_VIOLATION_CODE.equals(sqlState);
    }

    // DB 제약조건 위반이 소속 직원의 부서 참조에 해당하는지 확인
    private boolean isEmployeeDepartmentViolation(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {

            // Hibernate에서 SQLState와 FK 제약조건 이름 확인
            if (cause instanceof ConstraintViolationException violation
                && isForeignKeyViolation(violation.getSQLState())
                && EMPLOYEE_DEPARTMENT_FK.equalsIgnoreCase(violation.getConstraintName())) {
                return true;
            }

            // Hibernate에서 제약조건 이름을 확인하지 못한 경우 JDBC 예외 확인
            if (cause instanceof SQLException sqlException
                && isForeignKeyViolation(sqlException.getSQLState())) {

                String message = sqlException.getMessage();

                if (message == null) {
                    continue;
                }

                // PostgreSQL의 직원-부서 FK 제약조건 이름 확인
                if (message.contains("\"" + EMPLOYEE_DEPARTMENT_FK + "\"")) {
                    return true;
                }

                // 로컬 H2에서는 Hibernate가 FK 이름을 자동 생성한다.
                if (message.toUpperCase(Locale.ROOT)
                    .contains("EMPLOYEES FOREIGN KEY(DEPARTMENT_ID) REFERENCES")) {
                    return true;
                }
            }
        }

        return false;
    }
}
