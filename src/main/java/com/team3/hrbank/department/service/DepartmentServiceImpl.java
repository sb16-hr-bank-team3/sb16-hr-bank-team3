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

        // 1. 부서 이름 중복 검증
        if (departmentRepository.existsByName(request.name())) {
            throw new IllegalArgumentException("이미 존재하는 부서 이름입니다.");
        }

        // 2. Request DTO를 Entity로 변환
        Department department = departmentMapper.toEntity(request);

        // 3. 부서 데이터 저장
        Department savedDepartment = departmentRepository.save(department);

        // 4. Response DTO 변환 및 반환
        // 신규 부서는 소속 직원이 없으므로 직원 수를 0으로 반환
        return departmentMapper.toDto(savedDepartment, 0L);
    }

}
