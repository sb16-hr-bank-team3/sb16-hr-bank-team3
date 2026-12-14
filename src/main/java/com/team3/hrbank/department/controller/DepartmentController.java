package com.team3.hrbank.department.controller;

import com.team3.hrbank.department.dto.request.DepartmentCreateRequest;
import com.team3.hrbank.department.dto.request.DepartmentSearchRequest;
import com.team3.hrbank.department.dto.request.DepartmentUpdateRequest;
import com.team3.hrbank.department.dto.response.DepartmentDto;
import com.team3.hrbank.department.service.DepartmentService;
import com.team3.hrbank.global.dto.CursorPageResponse;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/departments")
public class DepartmentController implements DepartmentApi {

    private final DepartmentService departmentService;

    @Override
    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<DepartmentDto> createDepartment(
        @Valid @RequestBody DepartmentCreateRequest request
    ) {
        DepartmentDto department = departmentService.create(request);

        return ResponseEntity.ok(department);
    }

    @Override
    @PatchMapping(
        value = "/{id}",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<DepartmentDto> updateDepartment(
        @PathVariable("id") Long id,
        @Valid @RequestBody DepartmentUpdateRequest request
    ) {
        DepartmentDto department = departmentService.update(id, request);

        return ResponseEntity.ok(department);
    }

    @Override
    @GetMapping(
        value = "/{id}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<DepartmentDto> findById(
        @PathVariable("id") Long id
    ) {
        return ResponseEntity.ok(departmentService.findById(id));
    }

    @Override
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CursorPageResponse<DepartmentDto>> getAllDepartments(
        @Valid @ModelAttribute DepartmentSearchRequest request
    ) {
        return ResponseEntity.ok(departmentService.findAll(request));
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(
        @PathVariable("id") Long id
    ) {
        departmentService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
