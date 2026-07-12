package com.utku.studentmanagementapi.mapper;

import com.utku.studentmanagementapi.dto.request.StudentCreateRequest;
import com.utku.studentmanagementapi.dto.request.StudentUpdateRequest;
import com.utku.studentmanagementapi.dto.response.StudentResponse;
import com.utku.studentmanagementapi.entity.Department;
import com.utku.studentmanagementapi.entity.Student;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class StudentMapperTest {

    private final StudentMapper studentMapper = new StudentMapper();

    @Test
    void toStudent_shouldMapCreateRequestToStudent() {
        LocalDate birthDate = LocalDate.of(2000, 1, 15);
        StudentCreateRequest request = new StudentCreateRequest(
                "John",
                "Doe",
                "john.doe@example.com",
                birthDate,
                "5551234567",
                1L
        );

        Student student = studentMapper.toStudent(request);

        assertThat(student.getFirstName()).isEqualTo("John");
        assertThat(student.getLastName()).isEqualTo("Doe");
        assertThat(student.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(student.getBirthDate()).isEqualTo(birthDate);
        assertThat(student.getPhoneNumber()).isEqualTo("5551234567");
        assertThat(student.getDepartment()).isNull();
        assertThat(student.isActive()).isFalse();
        assertThat(student.getEnrollmentDate()).isNull();
        assertThat(student.getCreatedAt()).isNull();
        assertThat(student.getUpdatedAt()).isNull();
    }

    @Test
    void updateStudentFromRequest_shouldUpdateStudentFields() {
        LocalDate enrollmentDate = LocalDate.of(2026, 7, 13);
        LocalDateTime createdAt = LocalDateTime.of(2026, 7, 13, 10, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2026, 7, 13, 11, 0);
        Department department = Department.builder()
                .id(1L)
                .name("Computer Engineering")
                .code("CENG")
                .active(true)
                .build();
        Student student = Student.builder()
                .id(10L)
                .firstName("Old")
                .lastName("Name")
                .email("old@example.com")
                .birthDate(LocalDate.of(1999, 1, 1))
                .phoneNumber("5550000000")
                .active(true)
                .enrollmentDate(enrollmentDate)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .department(department)
                .build();

        LocalDate birthDate = LocalDate.of(2001, 5, 20);
        StudentUpdateRequest request = new StudentUpdateRequest(
                "Jane",
                "Doe",
                "jane.doe@example.com",
                birthDate,
                "5559876543",
                2L
        );

        studentMapper.updateStudentFromRequest(student, request);

        assertThat(student.getFirstName()).isEqualTo("Jane");
        assertThat(student.getLastName()).isEqualTo("Doe");
        assertThat(student.getEmail()).isEqualTo("jane.doe@example.com");
        assertThat(student.getBirthDate()).isEqualTo(birthDate);
        assertThat(student.getPhoneNumber()).isEqualTo("5559876543");
        assertThat(student.getId()).isEqualTo(10L);
        assertThat(student.isActive()).isTrue();
        assertThat(student.getEnrollmentDate()).isEqualTo(enrollmentDate);
        assertThat(student.getCreatedAt()).isEqualTo(createdAt);
        assertThat(student.getUpdatedAt()).isEqualTo(updatedAt);
        assertThat(student.getDepartment()).isSameAs(department);
    }

    @Test
    void toResponse_shouldMapStudentAndDepartmentToStudentResponse() {
        LocalDate birthDate = LocalDate.of(2000, 1, 15);
        LocalDate enrollmentDate = LocalDate.of(2026, 7, 13);
        LocalDateTime createdAt = LocalDateTime.of(2026, 7, 13, 10, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2026, 7, 13, 11, 0);

        Department department = Department.builder()
                .id(1L)
                .name("Computer Engineering")
                .code("CENG")
                .active(true)
                .build();

        Student student = Student.builder()
                .id(10L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .birthDate(birthDate)
                .phoneNumber("5551234567")
                .active(true)
                .enrollmentDate(enrollmentDate)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .department(department)
                .build();

        StudentResponse response = studentMapper.toResponse(student);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.lastName()).isEqualTo("Doe");
        assertThat(response.email()).isEqualTo("john.doe@example.com");
        assertThat(response.birthDate()).isEqualTo(birthDate);
        assertThat(response.phoneNumber()).isEqualTo("5551234567");
        assertThat(response.active()).isTrue();
        assertThat(response.enrollmentDate()).isEqualTo(enrollmentDate);
        assertThat(response.createdAt()).isEqualTo(createdAt);
        assertThat(response.updatedAt()).isEqualTo(updatedAt);
        assertThat(response.departmentId()).isEqualTo(1L);
        assertThat(response.departmentName()).isEqualTo("Computer Engineering");
    }

    @Test
    void toResponse_shouldMapNullDepartmentFields_whenStudentHasNoDepartment() {
        Student student = Student.builder()
                .id(10L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .active(true)
                .build();

        StudentResponse response = studentMapper.toResponse(student);

        assertThat(response.departmentId()).isNull();
        assertThat(response.departmentName()).isNull();
    }
}
