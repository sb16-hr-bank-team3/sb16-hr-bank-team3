package com.team3.hrbank.employee.mapper;

import com.team3.hrbank.employee.dto.response.EmployeeDto;
import com.team3.hrbank.employee.entity.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    @Mapping(source = "department.id", target = "departmentId")
    @Mapping(source = "department.name", target = "departmentName")
    @Mapping(source = "profileImage.id", target = "profileImageId")
    EmployeeDto toDto(Employee employee);
}
