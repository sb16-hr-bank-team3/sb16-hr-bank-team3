package com.team3.hrbank.department.service;

import com.team3.hrbank.department.dto.request.DepartmentCreateRequest;
import com.team3.hrbank.department.dto.response.DepartmentDto;
import com.team3.hrbank.department.entity.Department;
import com.team3.hrbank.department.mapper.DepartmentMapper;
import com.team3.hrbank.department.repository.DepartmentRepository;

import lombok.RequiredArgsConstructor;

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

        // 2. 부서 이름 중복 검증 (대소문자 구분 없이)
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("이미 존재하는 부서 이름입니다.");
        }

        // 3. 정규화된 Request DTO 생성 및 Entity 변환
        DepartmentCreateRequest normalizedRequest = new DepartmentCreateRequest(
            name,
            request.description(),
            request.establishedDate()
        );

        Department department = departmentMapper.toEntity(normalizedRequest);

        // 4. 부서 데이터 저장
        Department savedDepartment = departmentRepository.save(department);

        // 5. Response DTO 변환 및 반환
        // 신규 부서는 소속 직원이 없으므로 직원 수를 0으로 반환
        return departmentMapper.toDto(savedDepartment, 0L);
    }

}
