package com.team3.hrbank.department.service;

import com.team3.hrbank.department.entity.Department;
import com.team3.hrbank.department.repository.DepartmentRepository;
import com.team3.hrbank.department.repository.projection.DepartmentEmployeeCountProjection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentEmployeeCount {

    private final DepartmentRepository departmentRepository;

    // 현재 조회된 부서의 소속 직원 수 일괄 집계
    public Map<Long, Long> countByDepartments(
        List<Department> departments
    ) {

        // 1. 조회 대상 부서가 없으면 DB 조회 없이 빈 결과 반환
        if (departments.isEmpty()) {
            return Map.of();
        }

        // 2. 조회 대상 부서 ID 목록 추출
        List<Long> departmentIds = departments.stream()
            .map(Department::getId)
            .distinct()
            .toList();

        // 3. 모든 조회 대상 부서의 기본 직원 수를 0으로 설정
        Map<Long, Long> employeeCounts = new HashMap<>();

        for (Long departmentId : departmentIds) {
            employeeCounts.put(departmentId, 0L);
        }

        // 4. 여러 부서의 소속 직원 수를 DB에서 일괄 집계
        List<DepartmentEmployeeCountProjection> counts =
            departmentRepository.countEmployeesByDepartmentIds(
                departmentIds
            );

        // 5. 실제 집계 결과를 부서 ID 기준으로 매핑
        for (DepartmentEmployeeCountProjection count : counts) {
            employeeCounts.put(
                count.getDepartmentId(),
                count.getEmployeeCount()
            );
        }

        return employeeCounts;
    }
}
