package com.team3.hrbank.employee.service;

import com.team3.hrbank.employee.dto.request.EmployeeCountRequest;
import com.team3.hrbank.employee.dto.request.EmployeeCreateRequest;
import com.team3.hrbank.employee.dto.request.EmployeeDistributionRequest;
import com.team3.hrbank.employee.dto.request.EmployeeSearchRequest;
import com.team3.hrbank.employee.dto.request.EmployeeTrendRequest;
import com.team3.hrbank.employee.dto.request.EmployeeUpdateRequest;
import com.team3.hrbank.employee.dto.response.EmployeeDistributionDto;
import com.team3.hrbank.employee.dto.response.EmployeeDto;
import com.team3.hrbank.employee.dto.response.EmployeeTrendDto;
import com.team3.hrbank.global.dto.CursorPageResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface EmployeeService {
    EmployeeDto create(EmployeeCreateRequest request, MultipartFile profile, String ipAddress);
    EmployeeDto findById(Long id);
    EmployeeDto update(Long id, EmployeeUpdateRequest request, MultipartFile profile, String ipAddress);
    CursorPageResponse<EmployeeDto> findAll(EmployeeSearchRequest request);
    long count(EmployeeCountRequest request);
    List<EmployeeDistributionDto> getDistribution(EmployeeDistributionRequest request);
    void delete(Long id, String ipAddress);
    List<EmployeeTrendDto> getTrend(EmployeeTrendRequest request);
}
