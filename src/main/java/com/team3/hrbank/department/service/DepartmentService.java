package com.team3.hrbank.department.service;

import com.team3.hrbank.department.dto.request.DepartmentCreateRequest;
import com.team3.hrbank.department.dto.request.DepartmentSearchRequest;
import com.team3.hrbank.department.dto.request.DepartmentUpdateRequest;
import com.team3.hrbank.department.dto.response.DepartmentDto;
import com.team3.hrbank.global.dto.CursorPageResponse;

public interface DepartmentService {

    DepartmentDto create(DepartmentCreateRequest request);

    DepartmentDto update(Long id, DepartmentUpdateRequest request);

    DepartmentDto findById(Long id);

    CursorPageResponse<DepartmentDto> findAll(DepartmentSearchRequest request);

    void delete(Long id);
}
