package com.team3.hrbank.department.mapper;

import com.team3.hrbank.department.dto.request.DepartmentCreateRequest;
import com.team3.hrbank.department.dto.request.DepartmentUpdateRequest;
import com.team3.hrbank.department.dto.response.DepartmentDto;
import com.team3.hrbank.department.entity.Department;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    Department toEntity(DepartmentCreateRequest request);

    @Mapping(source = "employeeCount", target = "employeeCount")
    DepartmentDto toDto(Department department, Long employeeCount);

    // Setter 대신 Entity의 update() 메서드를 활용하여 수정 데이터 반영
    default void updateEntity(
        DepartmentUpdateRequest request,
        Department department
    ) {

        // 수정 요청 객체가 없는 경우 변경하지 않음
        if (request == null) {
            return;
        }

        // PATCH 부분 수정: 요청 필드가 null이면 기존 값을 유지
        department.update(
            request.name() != null
                ? request.name().trim() : department.getName(),

            request.description() != null
                ? request.description() : department.getDescription(),

            request.establishedDate() != null
                ? request.establishedDate() : department.getEstablishedDate()
        );
    }
}
