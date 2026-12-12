package com.team3.hrbank.department.repository;

import com.team3.hrbank.department.entity.Department;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.jpa.domain.Specification;

public final class DepartmentSpecification {

    private DepartmentSpecification() {
    }

    // 부서 이름 또는 설명을 기준으로 부분 일치 검색
    public static Specification<Department> nameOrDescriptionContains(
        String keyword
    ) {
        return (root, query, criteriaBuilder) -> {

            // 검색 조건이 없으면 전체 부서를 조회 대상으로 설정
            if (keyword == null || keyword.isBlank()) {
                return criteriaBuilder.conjunction();
            }

            // 검색어 앞뒤 공백 제거 및 소문자 변환
            Expression<String> searchKeyword = criteriaBuilder.lower(
                criteriaBuilder.literal(keyword.strip())
            );

            // 부서 이름 또는 설명 중 하나라도 일치하면 조회
            return criteriaBuilder.or(
                criteriaBuilder.gt(
                    criteriaBuilder.locate(
                        criteriaBuilder.lower(root.<String>get("name")),
                        searchKeyword
                    ),
                    0
                ),
                criteriaBuilder.gt(
                    criteriaBuilder.locate(
                        criteriaBuilder.lower(root.<String>get("description")),
                        searchKeyword
                    ),
                    0
                )
            );
        };
    }
}
