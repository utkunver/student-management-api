package com.utku.studentmanagementapi.controller;

import com.utku.studentmanagementapi.dto.request.StudentCreateRequest;
import com.utku.studentmanagementapi.dto.request.StudentUpdateRequest;
import com.utku.studentmanagementapi.dto.response.PageResponse;
import com.utku.studentmanagementapi.dto.response.StudentResponse;
import com.utku.studentmanagementapi.exception.BadRequestException;
import com.utku.studentmanagementapi.exception.DepartmentNotFoundException;
import com.utku.studentmanagementapi.exception.StudentAlreadyExistsException;
import com.utku.studentmanagementapi.exception.StudentNotFoundException;
import com.utku.studentmanagementapi.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StudentService studentService;

    @Test
    void getAllStudents_shouldReturnPageResponseAndPassQueryParameters() throws Exception {
        StudentResponse student = studentResponse(1L, "john.doe@example.com", 10L, "Computer Engineering");
        PageResponse<StudentResponse> response = new PageResponse<>(
                List.of(student),
                1,
                5,
                12,
                3,
                false,
                false
        );

        when(studentService.getAllStudents(true, 1, 5, "email", "desc"))
                .thenReturn(response);

        mockMvc.perform(get("/api/students")
                        .param("includeInactive", "true")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sortBy", "email")
                        .param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.content[0].departmentId").value(10))
                .andExpect(jsonPath("$.content[0].departmentName").value("Computer Engineering"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalElements").value(12))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.first").value(false))
                .andExpect(jsonPath("$.last").value(false));

        verify(studentService).getAllStudents(true, 1, 5, "email", "desc");
    }

    @Test
    void getAllStudents_shouldUseDefaultQueryParameters() throws Exception {
        PageResponse<StudentResponse> response = new PageResponse<>(List.of(), 0, 10, 0, 0, true, true);

        when(studentService.getAllStudents(false, 0, 10, "id", "asc"))
                .thenReturn(response);

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10));

        verify(studentService).getAllStudents(false, 0, 10, "id", "asc");
    }

    @Test
    void getAllStudents_shouldReturnBadRequest_whenServiceRejectsParameters() throws Exception {
        String message = "Invalid sort by parameter. Allowed values: id, firstName, lastName, email, createdAt";
        when(studentService.getAllStudents(false, 0, 10, "unknownField", "asc"))
                .thenThrow(new BadRequestException(message));

        mockMvc.perform(get("/api/students")
                        .param("sortBy", "unknownField"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(message))
                .andExpect(jsonPath("$.path").value("/api/students"));

        verify(studentService).getAllStudents(false, 0, 10, "unknownField", "asc");
    }

    @Test
    void getStudentById_shouldReturnStudent() throws Exception {
        when(studentService.getStudentById(1L))
                .thenReturn(studentResponse(1L, "john.doe@example.com", 10L, "Computer Engineering"));

        mockMvc.perform(get("/api/students/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.departmentId").value(10));

        verify(studentService).getStudentById(1L);
    }

    @Test
    void getStudentById_shouldReturnNotFound_whenStudentDoesNotExist() throws Exception {
        when(studentService.getStudentById(99L))
                .thenThrow(new StudentNotFoundException(99L));

        mockMvc.perform(get("/api/students/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/api/students/99"));

        verify(studentService).getStudentById(99L);
    }

    @Test
    void createStudent_shouldReturnCreatedStudent() throws Exception {
        StudentCreateRequest request = createRequest("john.doe@example.com", 10L);
        StudentResponse response = studentResponse(1L, "john.doe@example.com", 10L, "Computer Engineering");

        when(studentService.createStudent(request)).thenReturn(response);

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.departmentName").value("Computer Engineering"));

        verify(studentService).createStudent(request);
    }

    @Test
    void createStudent_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {
        StudentCreateRequest request = new StudentCreateRequest(
                "",
                "",
                "not-an-email",
                LocalDate.now().plusDays(1),
                "abc",
                null
        );

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/students"))
                .andExpect(jsonPath("$.errors.firstName").value("First name is required"))
                .andExpect(jsonPath("$.errors.lastName").value("Last name is required"))
                .andExpect(jsonPath("$.errors.email").value("Email is not valid"))
                .andExpect(jsonPath("$.errors.birthDate").value("Birth date must be in the past"))
                .andExpect(jsonPath("$.errors.phoneNumber").value("Phone number must contain only digits and be between 10 and 15 characters"))
                .andExpect(jsonPath("$.errors.departmentId").value("Department id is required"));

        verify(studentService, never()).createStudent(any());
    }

    @Test
    void createStudent_shouldReturnConflict_whenEmailAlreadyExists() throws Exception {
        StudentCreateRequest request = createRequest("john.doe@example.com", 10L);

        when(studentService.createStudent(request))
                .thenThrow(new StudentAlreadyExistsException("john.doe@example.com"));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Student with email: john.doe@example.com already exists"));

        verify(studentService).createStudent(request);
    }

    @Test
    void createStudent_shouldReturnNotFound_whenDepartmentDoesNotExist() throws Exception {
        StudentCreateRequest request = createRequest("john.doe@example.com", 99L);

        when(studentService.createStudent(request))
                .thenThrow(new DepartmentNotFoundException(99L));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Department not found with id: 99"));

        verify(studentService).createStudent(request);
    }

    @Test
    void updateStudent_shouldReturnUpdatedStudent() throws Exception {
        StudentUpdateRequest request = updateRequest("jane.doe@example.com", 20L);
        StudentResponse response = studentResponse(1L, "jane.doe@example.com", 20L, "Software Engineering");

        when(studentService.updateStudent(1L, request)).thenReturn(response);

        mockMvc.perform(put("/api/students/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("jane.doe@example.com"))
                .andExpect(jsonPath("$.departmentId").value(20))
                .andExpect(jsonPath("$.departmentName").value("Software Engineering"));

        verify(studentService).updateStudent(1L, request);
    }

    @Test
    void updateStudent_shouldReturnBadRequest_whenRequestIsInvalid() throws Exception {
        StudentUpdateRequest request = new StudentUpdateRequest(
                null,
                null,
                "not-an-email",
                LocalDate.now().plusDays(1),
                "abc",
                null
        );

        mockMvc.perform(put("/api/students/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/students/1"))
                .andExpect(jsonPath("$.errors.firstName").value("First name is required"))
                .andExpect(jsonPath("$.errors.lastName").value("Last name is required"))
                .andExpect(jsonPath("$.errors.email").value("Email is not valid"))
                .andExpect(jsonPath("$.errors.birthDate").value("Birth date must be in the past"))
                .andExpect(jsonPath("$.errors.phoneNumber").value("Phone number must contain only digits and be between 10 and 15 characters"))
                .andExpect(jsonPath("$.errors.departmentId").value("Department id is required"));

        verify(studentService, never()).updateStudent(anyLong(), any());
    }

    @Test
    void updateStudent_shouldReturnNotFound_whenStudentDoesNotExist() throws Exception {
        StudentUpdateRequest request = updateRequest("jane.doe@example.com", 20L);

        when(studentService.updateStudent(99L, request))
                .thenThrow(new StudentNotFoundException(99L));

        mockMvc.perform(put("/api/students/{id}", 99L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/api/students/99"));

        verify(studentService).updateStudent(99L, request);
    }

    @Test
    void updateStudent_shouldReturnConflict_whenEmailAlreadyExists() throws Exception {
        StudentUpdateRequest request = updateRequest("jane.doe@example.com", 20L);

        when(studentService.updateStudent(1L, request))
                .thenThrow(new StudentAlreadyExistsException("jane.doe@example.com"));

        mockMvc.perform(put("/api/students/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Student with email: jane.doe@example.com already exists"))
                .andExpect(jsonPath("$.path").value("/api/students/1"));

        verify(studentService).updateStudent(1L, request);
    }

    @Test
    void updateStudent_shouldReturnNotFound_whenDepartmentDoesNotExist() throws Exception {
        StudentUpdateRequest request = updateRequest("jane.doe@example.com", 99L);

        when(studentService.updateStudent(1L, request))
                .thenThrow(new DepartmentNotFoundException(99L));

        mockMvc.perform(put("/api/students/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Department not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/api/students/1"));

        verify(studentService).updateStudent(1L, request);
    }

    @Test
    void deleteStudent_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/students/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(studentService).deleteStudent(1L);
    }

    @Test
    void deleteStudent_shouldReturnNotFound_whenStudentDoesNotExist() throws Exception {
        doThrow(new StudentNotFoundException(99L))
                .when(studentService).deleteStudent(99L);

        mockMvc.perform(delete("/api/students/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/api/students/99"));

        verify(studentService).deleteStudent(99L);
    }

    private static StudentCreateRequest createRequest(String email, Long departmentId) {
        return new StudentCreateRequest(
                "John",
                "Doe",
                email,
                LocalDate.of(2000, 1, 15),
                "5551234567",
                departmentId
        );
    }

    private static StudentUpdateRequest updateRequest(String email, Long departmentId) {
        return new StudentUpdateRequest(
                "Jane",
                "Doe",
                email,
                LocalDate.of(2001, 5, 20),
                "5559876543",
                departmentId
        );
    }

    private static StudentResponse studentResponse(Long id, String email, Long departmentId, String departmentName) {
        return new StudentResponse(
                id,
                "John",
                "Doe",
                email,
                LocalDate.of(2000, 1, 15),
                "5551234567",
                true,
                LocalDate.of(2026, 7, 13),
                LocalDateTime.of(2026, 7, 13, 10, 0),
                LocalDateTime.of(2026, 7, 13, 11, 0),
                departmentId,
                departmentName
        );
    }
}
