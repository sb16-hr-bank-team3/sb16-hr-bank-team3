package com.team3.hrbank.department.mapper;

import com.team3.hrbank.department.dto.request.DepartmentCreateRequest;
import com.team3.hrbank.department.dto.response.DepartmentDto;
import com.team3.hrbank.department.entity.Department;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    Department toEntity(DepartmentCreateRequest request);

    @Mapping(target = "employeeCount", source = "employeeCount")
    DepartmentDto toDto(Department department, Long employeeCount);
}
