package com.team3.hrbank.department.service;

import com.team3.hrbank.department.dto.request.DepartmentSearchRequest;
import com.team3.hrbank.department.entity.Department;
import com.team3.hrbank.department.repository.DepartmentRepository;
import com.team3.hrbank.department.repository.DepartmentSort;
import com.team3.hrbank.department.repository.DepartmentSpecification;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentPagination {

    private final DepartmentRepository departmentRepository;

    // 검색 및 정렬 조건을 활용한 커서 기반 페이지 조회
    public DepartmentPageResult findPage(DepartmentSearchRequest request) {

        // 1. 요청 페이지 크기 검증
        int size = request.size();

        if (size < DepartmentSearchRequest.MIN_SIZE) {
            throw new IllegalArgumentException(
                "페이지 크기는 1 이상이어야 합니다."
            );
        }

        if (size > DepartmentSearchRequest.MAX_SIZE) {
            throw new IllegalArgumentException(
                "페이지 크기는 100 이하여야 합니다."
            );
        }

        // 2. 기존 동적 정렬 조건 생성
        Sort sort = DepartmentSort.create(
            request.sortField(),
            request.sortDirection()
        );

        Sort.Order primaryOrder = sort.iterator().next();

        String sortField = primaryOrder.getProperty();
        boolean asc = primaryOrder.isAscending();

        // 3. 커서 유효성 검증 및 조회 조건 생성
        Specification<Department> cursorSpec =
            DepartmentSpecification.afterCursor(
                sortField,
                request.cursor(),
                request.idAfter(),
                asc
            );

        // 4. 기존 동적 검색 조건 생성
        Specification<Department> searchSpec =
            DepartmentSpecification.nameOrDescriptionContains(
                request.nameOrDescription()
            );

        // 5. 검색 조건에 해당하는 전체 부서 수 조회
        long totalElements = departmentRepository.count(searchSpec);

        // 6. 검색 조건과 커서 조건을 결합하여 size + 1개 조회
        List<Department> rows = departmentRepository.findBy(
            searchSpec.and(cursorSpec),
            query -> query
                .sortBy(sort)
                .limit(size + 1)
                .all()
        );

        // 7. 다음 페이지 존재 여부 판단
        boolean hasNext = rows.size() > size;

        // 실제 응답 대상은 요청한 페이지 크기만큼 제한
        List<Department> content = hasNext
            ? List.copyOf(rows.subList(0, size))
            : List.copyOf(rows);

        // 8. 다음 페이지 조회에 사용할 커서 생성
        String nextCursor = null;
        Long nextIdAfter = null;

        if (hasNext) {

            Department last = content.get(content.size() - 1);

            nextCursor = switch (sortField) {
                case "name" -> last.getName();
                case "establishedDate" ->
                    last.getEstablishedDate().toString();

                default -> throw new IllegalStateException(
                    "지원하지 않는 정렬 기준입니다."
                );
            };

            nextIdAfter = last.getId();
        }

        // 9. 페이지 조회 결과 반환
        return new DepartmentPageResult(
            content,
            nextCursor,
            nextIdAfter,
            size,
            totalElements,
            hasNext
        );
    }
}
