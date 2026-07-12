package com.utku.studentmanagementapi.service;

import com.utku.studentmanagementapi.dto.request.DepartmentCreateRequest;
import com.utku.studentmanagementapi.dto.response.DepartmentResponse;
import com.utku.studentmanagementapi.entity.Department;
import com.utku.studentmanagementapi.exception.DepartmentAlreadyExistsException;
import com.utku.studentmanagementapi.exception.DepartmentInUseException;
import com.utku.studentmanagementapi.exception.DepartmentNotFoundException;
import com.utku.studentmanagementapi.mapper.DepartmentMapper;
import com.utku.studentmanagementapi.repository.DepartmentRepository;
import com.utku.studentmanagementapi.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private DepartmentMapper departmentMapper;
    @Mock
    private StudentRepository studentRepository;
    @InjectMocks
    private DepartmentService departmentService;

    @Test
    void createDepartment_shouldCreateActiveDepartment_whenCodeIsUnique() {
        DepartmentCreateRequest request = new DepartmentCreateRequest("Mathematics", "Math");

        Department department = Department.builder().name("Mathematics").code("Math").active(false).build();

        Department savedDepartment = Department.builder()
                .id(1L)
                .name("Mathematics")
                .code("Math")
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        DepartmentResponse response = new DepartmentResponse(
                1L,
                "Mathematics",
                "Math",
                true,
                LocalDateTime.now(),
                LocalDateTime.now());

        when(departmentRepository.existsByCodeIgnoreCase("MATH"))
                .thenReturn(false);
        when(departmentMapper.toDepartment(request))
                .thenReturn(department);
        when(departmentRepository.save(department))
                .thenReturn(savedDepartment);
        when(departmentMapper.toResponse(savedDepartment))
                .thenReturn(response);

        DepartmentResponse result = departmentService.createDepartment(request);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Mathematics");
        assertThat(result.code()).isEqualTo("Math");
        assertThat(result.active()).isTrue();

        assertThat(department.isActive()).isTrue();

        verify(departmentRepository).existsByCodeIgnoreCase("MATH");
        verify(departmentMapper).toDepartment(request);
        verify(departmentRepository).save(department);
        verify(departmentMapper).toResponse(savedDepartment);

    }

    @Test
    void createDepartment_shouldThrowException_whenCodeAlreadyExists() {
        DepartmentCreateRequest request = new DepartmentCreateRequest(
                "Mathematics",
                "math"
        );

        when(departmentRepository.existsByCodeIgnoreCase("MATH"))
                .thenReturn(true);

        assertThatThrownBy(() -> departmentService.createDepartment(request))
                .isInstanceOf(DepartmentAlreadyExistsException.class)
                .hasMessage("Department with code: MATH already exists");

        verify(departmentRepository).existsByCodeIgnoreCase("MATH");
        verify(departmentMapper, never()).toDepartment(any());
        verify(departmentRepository, never()).save(any());
    }

    @Test
    void deleteDepartment_shouldThrowException_whenDepartmentDoesNotExist() {
        when(departmentRepository.findByIdAndActiveTrue(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.deleteDepartment(99L))
                .isInstanceOf(DepartmentNotFoundException.class);

        verify(departmentRepository).findByIdAndActiveTrue(99L);
        verify(studentRepository, never()).existsByDepartment_IdAndActiveTrue(anyLong());
    }

    @Test
    void deleteDepartment_shouldThrowException_whenDepartmentHasActiveStudents() {
        Department department = Department.builder()
                .id(2L)
                .name("Software Engineering")
                .code("SENG")
                .active(true)
                .build();

        when(departmentRepository.findByIdAndActiveTrue(2L))
                .thenReturn(Optional.of(department));

        when(studentRepository.existsByDepartment_IdAndActiveTrue(2L))
                .thenReturn(true);

        assertThatThrownBy(() -> departmentService.deleteDepartment(2L))
                .isInstanceOf(DepartmentInUseException.class)
                .hasMessage("Department cannot be deleted because it has active students. Department id: 2");

        assertThat(department.isActive()).isTrue();

        verify(departmentRepository).findByIdAndActiveTrue(2L);
        verify(studentRepository).existsByDepartment_IdAndActiveTrue(2L);
    }

    @Test
    void deleteDepartment_shouldSetActiveFalse_whenDepartmentHasNoActiveStudents() {
        Department department = Department.builder()
                .id(3L)
                .name("Mathematics")
                .code("MATH")
                .active(true)
                .build();

        when(departmentRepository.findByIdAndActiveTrue(3L))
                .thenReturn(Optional.of(department));

        when(studentRepository.existsByDepartment_IdAndActiveTrue(3L))
                .thenReturn(false);

        departmentService.deleteDepartment(3L);

        assertThat(department.isActive()).isFalse();

        verify(departmentRepository).findByIdAndActiveTrue(3L);
        verify(studentRepository).existsByDepartment_IdAndActiveTrue(3L);
    }

}
