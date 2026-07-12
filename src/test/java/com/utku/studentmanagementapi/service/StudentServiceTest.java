package com.utku.studentmanagementapi.service;

import com.utku.studentmanagementapi.dto.request.StudentCreateRequest;
import com.utku.studentmanagementapi.dto.request.StudentUpdateRequest;
import com.utku.studentmanagementapi.dto.response.PageResponse;
import com.utku.studentmanagementapi.dto.response.StudentResponse;
import com.utku.studentmanagementapi.entity.Department;
import com.utku.studentmanagementapi.entity.Student;
import com.utku.studentmanagementapi.exception.BadRequestException;
import com.utku.studentmanagementapi.exception.DepartmentNotFoundException;
import com.utku.studentmanagementapi.exception.StudentAlreadyExistsException;
import com.utku.studentmanagementapi.exception.StudentNotFoundException;
import com.utku.studentmanagementapi.mapper.StudentMapper;
import com.utku.studentmanagementapi.repository.DepartmentRepository;
import com.utku.studentmanagementapi.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private StudentMapper studentMapper;
    @Mock
    private DepartmentRepository departmentRepository;
    @InjectMocks
    private StudentService studentService;

    @Test
    void createStudent_shouldCreateActiveStudent_whenEmailIsUniqueAndDepartmentExists() {
        StudentCreateRequest request = createRequest("john.doe@example.com", 1L);
        Department department = department(1L, "Computer Engineering", "CENG");
        Student student = Student.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .build();
        Student savedStudent = Student.builder()
                .id(10L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .active(true)
                .department(department)
                .build();
        StudentResponse response = response(10L, "john.doe@example.com", 1L, "Computer Engineering");

        when(studentRepository.existsByEmailIgnoreCase("john.doe@example.com")).thenReturn(false);
        when(departmentRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(department));
        when(studentMapper.toStudent(request)).thenReturn(student);
        when(studentRepository.save(student)).thenReturn(savedStudent);
        when(studentMapper.toResponse(savedStudent)).thenReturn(response);

        LocalDate before = LocalDate.now();
        StudentResponse result = studentService.createStudent(request);
        LocalDate after = LocalDate.now();

        assertThat(result.id()).isEqualTo(10L);
        assertThat(result.email()).isEqualTo("john.doe@example.com");
        assertThat(result.departmentId()).isEqualTo(1L);
        assertThat(student.isActive()).isTrue();
        assertThat(student.getDepartment()).isSameAs(department);
        assertThat(student.getEnrollmentDate()).isBetween(before, after);

        verify(studentRepository).existsByEmailIgnoreCase("john.doe@example.com");
        verify(departmentRepository).findByIdAndActiveTrue(1L);
        verify(studentMapper).toStudent(request);
        verify(studentRepository).save(student);
        verify(studentMapper).toResponse(savedStudent);
    }

    @Test
    void createStudent_shouldThrowException_whenEmailAlreadyExists() {
        StudentCreateRequest request = createRequest("john.doe@example.com", 1L);

        when(studentRepository.existsByEmailIgnoreCase("john.doe@example.com")).thenReturn(true);

        assertThatThrownBy(() -> studentService.createStudent(request))
                .isInstanceOf(StudentAlreadyExistsException.class)
                .hasMessage("Student with email: john.doe@example.com already exists");

        verify(studentRepository).existsByEmailIgnoreCase("john.doe@example.com");
        verify(departmentRepository, never()).findByIdAndActiveTrue(anyLong());
        verify(studentMapper, never()).toStudent(any());
        verify(studentRepository, never()).save(any());
    }

    @Test
    void createStudent_shouldThrowException_whenDepartmentDoesNotExist() {
        StudentCreateRequest request = createRequest("john.doe@example.com", 99L);

        when(studentRepository.existsByEmailIgnoreCase("john.doe@example.com")).thenReturn(false);
        when(departmentRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.createStudent(request))
                .isInstanceOf(DepartmentNotFoundException.class)
                .hasMessage("Department not found with id: 99");

        verify(studentRepository).existsByEmailIgnoreCase("john.doe@example.com");
        verify(departmentRepository).findByIdAndActiveTrue(99L);
        verify(studentMapper, never()).toStudent(any());
        verify(studentRepository, never()).save(any());
    }

    @Test
    void getAllStudents_shouldUseActiveStudentsOnlyAndMapPage_whenIncludeInactiveIsFalse() {
        Department department = department(1L, "Computer Engineering", "CENG");
        Student student = student(10L, "john.doe@example.com", department);
        Pageable pageable = PageRequest.of(0, 5, Sort.by(Sort.Direction.ASC, "id"));
        Page<Student> page = new PageImpl<>(List.of(student), pageable, 1);
        StudentResponse response = response(10L, "john.doe@example.com", 1L, "Computer Engineering");

        when(studentRepository.findAllByActiveTrue(pageable)).thenReturn(page);
        when(studentMapper.toResponse(student)).thenReturn(response);

        PageResponse<StudentResponse> result = studentService.getAllStudents(false, 0, 5, "id", "asc");

        assertThat(result.content()).containsExactly(response);
        assertThat(result.page()).isEqualTo(0);
        assertThat(result.size()).isEqualTo(5);
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.totalPages()).isEqualTo(1);
        assertThat(result.first()).isTrue();
        assertThat(result.last()).isTrue();

        verify(studentRepository).findAllByActiveTrue(pageable);
        verify(studentRepository, never()).findAll(any(Pageable.class));
        verify(studentMapper).toResponse(student);
    }

    @Test
    void getAllStudents_shouldUseAllStudents_whenIncludeInactiveIsTrue() {
        Student student = student(10L, "john.doe@example.com", department(1L, "Computer Engineering", "CENG"));
        Pageable pageable = PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "email"));
        Page<Student> page = new PageImpl<>(List.of(student), pageable, 3);
        StudentResponse response = response(10L, "john.doe@example.com", 1L, "Computer Engineering");

        when(studentRepository.findAll(pageable)).thenReturn(page);
        when(studentMapper.toResponse(student)).thenReturn(response);

        PageResponse<StudentResponse> result = studentService.getAllStudents(true, 1, 2, "email", "desc");

        assertThat(result.content()).containsExactly(response);
        assertThat(result.page()).isEqualTo(1);
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.totalElements()).isEqualTo(3);
        assertThat(result.totalPages()).isEqualTo(2);
        assertThat(result.first()).isFalse();
        assertThat(result.last()).isTrue();

        verify(studentRepository).findAll(pageable);
        verify(studentRepository, never()).findAllByActiveTrue(any(Pageable.class));
        verify(studentMapper).toResponse(student);
    }

    @Test
    void getAllStudents_shouldThrowException_whenPageIsNegative() {
        assertThatThrownBy(() -> studentService.getAllStudents(false, -1, 10, "id", "asc"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Page number cannot be negative");

        verify(studentRepository, never()).findAll(any(Pageable.class));
        verify(studentRepository, never()).findAllByActiveTrue(any(Pageable.class));
    }

    @Test
    void getAllStudents_shouldThrowException_whenSizeIsZero() {
        assertThatThrownBy(() -> studentService.getAllStudents(false, 0, 0, "id", "asc"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Page size must be greater than zero");

        verify(studentRepository, never()).findAll(any(Pageable.class));
        verify(studentRepository, never()).findAllByActiveTrue(any(Pageable.class));
    }

    @Test
    void getAllStudents_shouldThrowException_whenSizeExceedsMaximum() {
        assertThatThrownBy(() -> studentService.getAllStudents(false, 0, 101, "id", "asc"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Page size cannot be greater than 100");

        verify(studentRepository, never()).findAll(any(Pageable.class));
        verify(studentRepository, never()).findAllByActiveTrue(any(Pageable.class));
    }

    @Test
    void getAllStudents_shouldThrowException_whenDirectionIsInvalid() {
        assertThatThrownBy(() -> studentService.getAllStudents(false, 0, 10, "id", "up"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Direction must be either 'asc' or 'desc'");

        verify(studentRepository, never()).findAll(any(Pageable.class));
        verify(studentRepository, never()).findAllByActiveTrue(any(Pageable.class));
    }

    @Test
    void getAllStudents_shouldThrowException_whenSortByParameterIsInvalid() {
        assertThatThrownBy(() -> studentService.getAllStudents(false, 0, 10, "unknownField", "asc"))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Invalid sort by parameter. Allowed values: id, firstName, lastName, email, department, createdAt");

        verify(studentRepository, never()).findAll(any(Pageable.class));
        verify(studentRepository, never()).findAllByActiveTrue(any(Pageable.class));
    }

    @Test
    void getStudentById_shouldReturnMappedStudent_whenActiveStudentExists() {
        Student student = student(10L, "john.doe@example.com", department(1L, "Computer Engineering", "CENG"));
        StudentResponse response = response(10L, "john.doe@example.com", 1L, "Computer Engineering");

        when(studentRepository.findByIdAndActiveTrue(10L)).thenReturn(Optional.of(student));
        when(studentMapper.toResponse(student)).thenReturn(response);

        StudentResponse result = studentService.getStudentById(10L);

        assertThat(result).isSameAs(response);

        verify(studentRepository).findByIdAndActiveTrue(10L);
        verify(studentMapper).toResponse(student);
    }

    @Test
    void getStudentById_shouldThrowException_whenStudentDoesNotExist() {
        when(studentRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(99L))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessage("Student not found with id: 99");

        verify(studentRepository).findByIdAndActiveTrue(99L);
        verify(studentMapper, never()).toResponse(any());
    }

    @Test
    void updateStudent_shouldUpdateStudentAndDepartment_whenEmailIsUniqueAndDepartmentExists() {
        StudentUpdateRequest request = updateRequest("jane.doe@example.com", 2L);
        Student student = student(10L, "john.doe@example.com", department(1L, "Computer Engineering", "CENG"));
        Department newDepartment = department(2L, "Software Engineering", "SENG");
        StudentResponse response = response(10L, "jane.doe@example.com", 2L, "Software Engineering");

        when(studentRepository.findByIdAndActiveTrue(10L)).thenReturn(Optional.of(student));
        when(studentRepository.existsByEmailIgnoreCaseAndIdNot("jane.doe@example.com", 10L)).thenReturn(false);
        when(departmentRepository.findByIdAndActiveTrue(2L)).thenReturn(Optional.of(newDepartment));
        when(studentMapper.toResponse(student)).thenReturn(response);

        StudentResponse result = studentService.updateStudent(10L, request);

        assertThat(result).isSameAs(response);
        assertThat(student.getDepartment()).isSameAs(newDepartment);

        verify(studentRepository).findByIdAndActiveTrue(10L);
        verify(studentRepository).existsByEmailIgnoreCaseAndIdNot("jane.doe@example.com", 10L);
        verify(departmentRepository).findByIdAndActiveTrue(2L);
        verify(studentMapper).updateStudentFromRequest(student, request);
        verify(studentMapper).toResponse(student);
        verify(studentRepository, never()).save(any());
    }

    @Test
    void updateStudent_shouldThrowException_whenStudentDoesNotExist() {
        StudentUpdateRequest request = updateRequest("jane.doe@example.com", 2L);

        when(studentRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.updateStudent(99L, request))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessage("Student not found with id: 99");

        verify(studentRepository).findByIdAndActiveTrue(99L);
        verify(studentRepository, never()).existsByEmailIgnoreCaseAndIdNot(any(), anyLong());
        verify(departmentRepository, never()).findByIdAndActiveTrue(anyLong());
        verify(studentMapper, never()).updateStudentFromRequest(any(), any());
        verify(studentMapper, never()).toResponse(any());
    }

    @Test
    void updateStudent_shouldThrowException_whenEmailBelongsToAnotherStudent() {
        StudentUpdateRequest request = updateRequest("jane.doe@example.com", 2L);
        Student student = student(10L, "john.doe@example.com", department(1L, "Computer Engineering", "CENG"));

        when(studentRepository.findByIdAndActiveTrue(10L)).thenReturn(Optional.of(student));
        when(studentRepository.existsByEmailIgnoreCaseAndIdNot("jane.doe@example.com", 10L)).thenReturn(true);

        assertThatThrownBy(() -> studentService.updateStudent(10L, request))
                .isInstanceOf(StudentAlreadyExistsException.class)
                .hasMessage("Student with email: jane.doe@example.com already exists");

        verify(studentRepository).findByIdAndActiveTrue(10L);
        verify(studentRepository).existsByEmailIgnoreCaseAndIdNot("jane.doe@example.com", 10L);
        verify(departmentRepository, never()).findByIdAndActiveTrue(anyLong());
        verify(studentMapper, never()).updateStudentFromRequest(any(), any());
    }

    @Test
    void updateStudent_shouldThrowException_whenDepartmentDoesNotExist() {
        StudentUpdateRequest request = updateRequest("jane.doe@example.com", 99L);
        Student student = student(10L, "john.doe@example.com", department(1L, "Computer Engineering", "CENG"));

        when(studentRepository.findByIdAndActiveTrue(10L)).thenReturn(Optional.of(student));
        when(studentRepository.existsByEmailIgnoreCaseAndIdNot("jane.doe@example.com", 10L)).thenReturn(false);
        when(departmentRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.updateStudent(10L, request))
                .isInstanceOf(DepartmentNotFoundException.class)
                .hasMessage("Department not found with id: 99");

        verify(studentRepository).findByIdAndActiveTrue(10L);
        verify(studentRepository).existsByEmailIgnoreCaseAndIdNot("jane.doe@example.com", 10L);
        verify(departmentRepository).findByIdAndActiveTrue(99L);
        verify(studentMapper, never()).updateStudentFromRequest(any(), any());
        verify(studentMapper, never()).toResponse(any());
    }

    @Test
    void deleteStudent_shouldSetActiveFalse_whenActiveStudentExists() {
        Student student = student(10L, "john.doe@example.com", department(1L, "Computer Engineering", "CENG"));

        when(studentRepository.findByIdAndActiveTrue(10L)).thenReturn(Optional.of(student));

        studentService.deleteStudent(10L);

        assertThat(student.isActive()).isFalse();

        verify(studentRepository).findByIdAndActiveTrue(10L);
        verify(studentRepository, never()).save(any());
    }

    @Test
    void deleteStudent_shouldThrowException_whenStudentDoesNotExist() {
        when(studentRepository.findByIdAndActiveTrue(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.deleteStudent(99L))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessage("Student not found with id: 99");

        verify(studentRepository).findByIdAndActiveTrue(99L);
        verify(studentRepository, never()).save(any());
    }

    private StudentCreateRequest createRequest(String email, Long departmentId) {
        return new StudentCreateRequest(
                "John",
                "Doe",
                email,
                LocalDate.of(2000, 1, 15),
                "5551234567",
                departmentId
        );
    }

    private StudentUpdateRequest updateRequest(String email, Long departmentId) {
        return new StudentUpdateRequest(
                "Jane",
                "Doe",
                email,
                LocalDate.of(2001, 5, 20),
                "5559876543",
                departmentId
        );
    }

    private Department department(Long id, String name, String code) {
        return Department.builder()
                .id(id)
                .name(name)
                .code(code)
                .active(true)
                .build();
    }

    private Student student(Long id, String email, Department department) {
        return Student.builder()
                .id(id)
                .firstName("John")
                .lastName("Doe")
                .email(email)
                .birthDate(LocalDate.of(2000, 1, 15))
                .phoneNumber("5551234567")
                .active(true)
                .department(department)
                .build();
    }

    private StudentResponse response(Long id, String email, Long departmentId, String departmentName) {
        return new StudentResponse(
                id,
                "John",
                "Doe",
                email,
                LocalDate.of(2000, 1, 15),
                "5551234567",
                true,
                LocalDate.of(2026, 7, 13),
                null,
                null,
                departmentId,
                departmentName
        );
    }
}
