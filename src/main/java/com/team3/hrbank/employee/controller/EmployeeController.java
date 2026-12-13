package com.team3.hrbank.employee.controller;

import com.team3.hrbank.employee.dto.request.EmployeeCountRequest;
import com.team3.hrbank.employee.dto.request.EmployeeCreateRequest;
import com.team3.hrbank.employee.dto.request.EmployeeDistributionRequest;
import com.team3.hrbank.employee.dto.request.EmployeeSearchRequest;
import com.team3.hrbank.employee.dto.request.EmployeeTrendRequest;
import com.team3.hrbank.employee.dto.request.EmployeeUpdateRequest;
import com.team3.hrbank.employee.dto.response.EmployeeDistributionDto;
import com.team3.hrbank.employee.dto.response.EmployeeDto;
import com.team3.hrbank.employee.dto.response.EmployeeTrendDto;
import com.team3.hrbank.employee.service.EmployeeService;
import com.team3.hrbank.global.dto.CursorPageResponse;
import com.team3.hrbank.global.util.ClientIpUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController implements EmployeeApi{

    private final EmployeeService employeeService;

    @Override
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EmployeeDto> create(
        @RequestPart("employee") @Valid EmployeeCreateRequest request,
        @RequestPart(value = "profile", required = false) MultipartFile profile,
        HttpServletRequest httpServletRequest
        ) {
        String ipAddress = ClientIpUtils.getClientIp(httpServletRequest);
        return ResponseEntity.ok(employeeService.create(request, profile, ipAddress));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(employeeService.findById(id));
    }

    @Override
    @PatchMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EmployeeDto> update(
        @PathVariable Long id,
        @RequestPart("employee") @Valid EmployeeUpdateRequest request,
        @RequestPart(value = "profile", required = false) MultipartFile profile,
        HttpServletRequest httpServletRequest
    ) {
        String ipAddress = ClientIpUtils.getClientIp(httpServletRequest);
        return ResponseEntity.ok(employeeService.update(id, request, profile, ipAddress));
    }

    @Override
    @GetMapping
    public ResponseEntity<CursorPageResponse<EmployeeDto>> findAll(
        @Valid @ModelAttribute EmployeeSearchRequest request) {
        return ResponseEntity.ok(employeeService.findAll(request));
    }

    @Override
    @GetMapping("/count")
    public ResponseEntity<Long> count(
        @Valid @ModelAttribute EmployeeCountRequest request) {
        return ResponseEntity.ok(employeeService.count(request));
    }

    @Override
    @GetMapping("/stats/distribution")
    public ResponseEntity<List<EmployeeDistributionDto>> getDistribution(
            @Valid @ModelAttribute EmployeeDistributionRequest request) {
        return ResponseEntity.ok(employeeService.getDistribution(request));
    }

    @Override
    @GetMapping("/stats/trend")
    public ResponseEntity<List<EmployeeTrendDto>> getTrend(
        @Valid @ModelAttribute EmployeeTrendRequest request) {
        return ResponseEntity.ok(employeeService.getTrend(request));
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, HttpServletRequest httpRequest) {
        String ipAddress = ClientIpUtils.getClientIp(httpRequest);
        employeeService.delete(id, ipAddress);
        return ResponseEntity.noContent().build();
    }
}
