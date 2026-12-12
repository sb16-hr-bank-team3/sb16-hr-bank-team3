package com.team3.hrbank.department.service;

import com.team3.hrbank.department.entity.Department;
import java.util.List;

// 부서 목록 페이지 조회 결과
public record DepartmentPageResult(

    List<Department> content,
    String nextCursor,
    Long nextIdAfter,
    int size,
    long totalElements,
    boolean hasNext

) {
}
