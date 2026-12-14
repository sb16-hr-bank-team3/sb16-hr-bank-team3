package com.team3.hrbank.department.controller;

import com.team3.hrbank.department.service.DepartmentService;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DepartmentController.class)
class DepartmentControllerTest {

    private static final String DEPARTMENT_URL = "/api/departments/{id}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentService departmentService;

    @Test
    void deleteDepartmentReturnsNoContent() throws Exception {
        long id = 3_000_000_000L;

        mockMvc.perform(delete(DEPARTMENT_URL, id))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

        verify(departmentService).delete(id);
    }

    @Test
    void deleteDepartmentWithEmployeesReturnsBadRequest() throws Exception {
        String message = "소속 직원이 있는 부서는 삭제할 수 없습니다.";
        doThrow(new IllegalArgumentException(message)).when(departmentService).delete(1L);

        expectDeleteError(1L, 400, "IllegalArgumentException")
            .andExpect(jsonPath("$.details").value(message));
    }

    @Test
    void deleteMissingDepartmentReturnsNotFound() throws Exception {
        String message = "존재하지 않는 부서입니다.";
        doThrow(new NoSuchElementException(message)).when(departmentService).delete(1L);

        expectDeleteError(1L, 404, "NoSuchElementException")
            .andExpect(jsonPath("$.details").value(message));
    }

    @Test
    void deleteDepartmentWithInvalidIdReturnsBadRequest() throws Exception {
        expectDeleteError("abc", 400, "MethodArgumentTypeMismatchException");

        verifyNoInteractions(departmentService);
    }

    @Test
    void deleteDepartmentWithUnexpectedExceptionReturnsServerError() throws Exception {
        doThrow(new RuntimeException("서버 오류")).when(departmentService).delete(1L);

        expectDeleteError(1L, 500, "RuntimeException")
            .andExpect(jsonPath("$.details").value("서버 오류"));
    }

    private ResultActions expectDeleteError(Object id, int statusCode, String exceptionName) throws Exception {
        return mockMvc.perform(delete(DEPARTMENT_URL, id))
            .andExpect(status().is(statusCode))
            .andExpect(jsonPath("$.timestamp").isNotEmpty())
            .andExpect(jsonPath("$.status").value(statusCode))
            .andExpect(jsonPath("$.message").value(exceptionName))
            .andExpect(jsonPath("$.details").isNotEmpty());
    }
}
