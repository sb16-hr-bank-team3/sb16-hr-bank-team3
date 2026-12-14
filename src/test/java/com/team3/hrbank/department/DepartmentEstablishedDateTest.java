package com.team3.hrbank.department;

import com.team3.hrbank.department.dto.request.DepartmentCreateRequest;
import com.team3.hrbank.department.dto.request.DepartmentUpdateRequest;
import com.team3.hrbank.department.service.DepartmentService;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("local")
@Transactional
class DepartmentEstablishedDateTest {

    @Autowired
    private DepartmentService service;

    @Autowired
    private EntityManager entityManager;

    @Test
    void preservesHistoricalDatesAfterCreateAndUpdate() {
        LocalDate initial = LocalDate.of(1900, 1, 1);
        Long id = service.create(new DepartmentCreateRequest("설립일 회귀 검증", "테스트", initial)).id();
        assertStoredDate(id, initial);

        LocalDate revised = LocalDate.of(1582, 10, 10);
        service.update(id, new DepartmentUpdateRequest(null, null, revised));
        assertStoredDate(id, revised);
    }

    private void assertStoredDate(Long id, LocalDate expected) {
        entityManager.flush();
        entityManager.clear();
        assertEquals(expected, service.findById(id).establishedDate());
    }
}
