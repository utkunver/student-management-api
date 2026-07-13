package com.utku.studentmanagementapi.controller;

import com.utku.studentmanagementapi.dto.request.DepartmentCreateRequest;
import com.utku.studentmanagementapi.dto.request.DepartmentUpdateRequest;
import com.utku.studentmanagementapi.dto.response.DepartmentResponse;
import com.utku.studentmanagementapi.exception.DepartmentAlreadyExistsException;
import com.utku.studentmanagementapi.exception.DepartmentInUseException;
import com.utku.studentmanagementapi.exception.DepartmentNotFoundException;
import com.utku.studentmanagementapi.service.DepartmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DepartmentController.class)
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private DepartmentService departmentService;

    @Test
    void getAllDepartments_shouldReturnDepartments() throws Exception {
        when(departmentService.getAllDepartments())
                .thenReturn(List.of(departmentResponse(1L, "Computer Engineering", "CENG")));

        mockMvc.perform(get("/api/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Computer Engineering"))
                .andExpect(jsonPath("$[0].code").value("CENG"))
                .andExpect(jsonPath("$[0].active").value(true));

        verify(departmentService).getAllDepartments();
    }

    @Test
    void getDepartmentById_shouldReturnDepartment() throws Exception {
        when(departmentService.getDepartmentById(1L))
                .thenReturn(departmentResponse(1L, "Computer Engineering", "CENG"));

        mockMvc.perform(get("/api/departments/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Computer Engineering"))
                .andExpect(jsonPath("$.code").value("CENG"));

        verify(departmentService).getDepartmentById(1L);
    }

    @Test
    void getDepartmentById_shouldReturnNotFound_whenDepartmentDoesNotExist() throws Exception {
        when(departmentService.getDepartmentById(99L))
                .thenThrow(new DepartmentNotFoundException(99L));

        mockMvc.perform(get("/api/departments/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Department not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/api/departments/99"));

        verify(departmentService).getDepartmentById(99L);
    }

    @Test
    void createDepartment_shouldReturnCreatedDepartment() throws Exception {
        DepartmentCreateRequest request = new DepartmentCreateRequest("Computer Engineering", "CENG");
        DepartmentResponse response = departmentResponse(1L, "Computer Engineering", "CENG");

        when(departmentService.createDepartment(request)).thenReturn(response);

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Computer Engineering"))
                .andExpect(jsonPath("$.code").value("CENG"));

        verify(departmentService).createDepartment(request);
    }

    @Test
    void createDepartment_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {
        DepartmentCreateRequest request = new DepartmentCreateRequest("", "C");

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/departments"))
                .andExpect(jsonPath("$.errors.name").value("Department name is required"))
                .andExpect(jsonPath("$.errors.code").value("Department code must contain only letters and numbers and be between 2 and 10 characters"));

        verify(departmentService, never()).createDepartment(any());
    }

    @Test
    void createDepartment_shouldReturnConflict_whenCodeAlreadyExists() throws Exception {
        DepartmentCreateRequest request = new DepartmentCreateRequest("Computer Engineering", "CENG");

        when(departmentService.createDepartment(request))
                .thenThrow(new DepartmentAlreadyExistsException("CENG"));

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Department with code: CENG already exists"));

        verify(departmentService).createDepartment(request);
    }

    @Test
    void updateDepartment_shouldReturnUpdatedDepartment() throws Exception {
        DepartmentUpdateRequest request = new DepartmentUpdateRequest("Software Engineering", "SENG");
        DepartmentResponse response = departmentResponse(1L, "Software Engineering", "SENG");

        when(departmentService.updateDepartment(1L, request)).thenReturn(response);

        mockMvc.perform(put("/api/departments/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Software Engineering"))
                .andExpect(jsonPath("$.code").value("SENG"));

        verify(departmentService).updateDepartment(1L, request);
    }

    @Test
    void updateDepartment_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {
        DepartmentUpdateRequest request = new DepartmentUpdateRequest("", "C");

        mockMvc.perform(put("/api/departments/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/departments/1"))
                .andExpect(jsonPath("$.errors.name").value("Department name is required"))
                .andExpect(jsonPath("$.errors.code").value("Department code must contain only letters and numbers and be between 2 and 10 characters"));

        verify(departmentService, never()).updateDepartment(anyLong(), any());
    }

    @Test
    void updateDepartment_shouldReturnNotFound_whenDepartmentDoesNotExist() throws Exception {
        DepartmentUpdateRequest request = new DepartmentUpdateRequest("Software Engineering", "SENG");

        when(departmentService.updateDepartment(99L, request))
                .thenThrow(new DepartmentNotFoundException(99L));

        mockMvc.perform(put("/api/departments/{id}", 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Department not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/api/departments/99"));

        verify(departmentService).updateDepartment(99L, request);
    }

    @Test
    void updateDepartment_shouldReturnConflict_whenCodeAlreadyExists() throws Exception {
        DepartmentUpdateRequest request = new DepartmentUpdateRequest("Software Engineering", "SENG");

        when(departmentService.updateDepartment(1L, request))
                .thenThrow(new DepartmentAlreadyExistsException("SENG"));

        mockMvc.perform(put("/api/departments/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Department with code: SENG already exists"))
                .andExpect(jsonPath("$.path").value("/api/departments/1"));

        verify(departmentService).updateDepartment(1L, request);
    }

    @Test
    void deleteDepartment_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/departments/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(departmentService).deleteDepartment(1L);
    }

    @Test
    void deleteDepartment_shouldReturnConflict_whenDepartmentHasActiveStudents() throws Exception {
        doThrow(new DepartmentInUseException(1L))
                .when(departmentService).deleteDepartment(1L);

        mockMvc.perform(delete("/api/departments/{id}", 1L))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Department cannot be deleted because it has active students. Department id: 1"))
                .andExpect(jsonPath("$.path").value("/api/departments/1"));

        verify(departmentService).deleteDepartment(1L);
    }

    private static DepartmentResponse departmentResponse(Long id, String name, String code) {
        LocalDateTime now = LocalDateTime.of(2026, 7, 13, 10, 0);
        return new DepartmentResponse(id, name, code, true, now, now);
    }
}
