package com.team3.hrbank.department.service;

import com.team3.hrbank.department.dto.request.DepartmentCreateRequest;
import com.team3.hrbank.department.dto.response.DepartmentDto;
import com.team3.hrbank.department.entity.Department;
import com.team3.hrbank.department.mapper.DepartmentMapper;
import com.team3.hrbank.department.repository.DepartmentRepository;

import lombok.RequiredArgsConstructor;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;

    @Override
    @Transactional
    public DepartmentDto create(DepartmentCreateRequest request) {

        // 1. 부서 이름 앞뒤 공백 제거
        String name = request.name().trim();

        // 2. 부서 이름 중복 검증
        if (departmentRepository.existsByName(name)) {
            throw new IllegalArgumentException("이미 존재하는 부서 이름입니다.");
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
                    "이미 존재하는 부서 이름입니다.", e
                );
            }

            // 부서 이름 중복과 관계없는 예외는 그대로 전달
            throw e;
        }

        // 5. Response DTO 변환 및 반환
        // 신규 부서는 소속 직원이 없으므로 직원 수를 0으로 반환
        return departmentMapper.toDto(savedDepartment, 0L);
    }

    // DB 제약조건 위반이 부서 이름 중복에 해당하는지 확인
    private boolean isDuplicateDepartmentName(Throwable e) {

        Throwable cause = e;

        while (cause != null) {

            if (cause instanceof ConstraintViolationException violation) {

                String constraintName = violation.getConstraintName();

                // PostgreSQL UNIQUE 위반 코드 및 부서명 제약조건 확인
                return "23505".equals(violation.getSQLState())
                    && (
                    "uk_departments_name".equals(constraintName)
                        || "uk_departments_name_ci".equals(constraintName)
                );
            }

            cause = cause.getCause();
        }

        return false;
    }

}
