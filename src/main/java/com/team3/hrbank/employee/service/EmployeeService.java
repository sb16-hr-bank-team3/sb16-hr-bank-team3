package com.team3.hrbank.employee.service;

import com.team3.hrbank.employee.dto.request.EmployeeCreateRequest;
import com.team3.hrbank.employee.dto.response.EmployeeDto;
import org.springframework.web.multipart.MultipartFile;

public interface EmployeeService {
    EmployeeDto create(EmployeeCreateRequest request, MultipartFile profile);
    EmployeeDto findById(Long id);
}
