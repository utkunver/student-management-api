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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;
    private final DepartmentRepository departmentRepository;


    public StudentService(StudentRepository studentRepository, StudentMapper studentMapper, DepartmentRepository departmentRepository) {
        this.studentRepository = studentRepository;
        this.studentMapper = studentMapper;
        this.departmentRepository = departmentRepository;
    }

    public StudentResponse createStudent(StudentCreateRequest request) {

        if (studentRepository.existsByEmailIgnoreCase(request.email())) {
            throw new StudentAlreadyExistsException(request.email());
        }

        Department department = departmentRepository.findByIdAndActiveTrue(request.departmentId()).orElseThrow(
                () -> new DepartmentNotFoundException(request.departmentId())
        );

        Student student = studentMapper.toStudent(request);

        student.setDepartment(department);

        student.setActive(true);
        student.setEnrollmentDate(LocalDate.now());

        Student savedStudent = studentRepository.save(student);

        return studentMapper.toResponse(savedStudent);
    }

    @Transactional(readOnly = true)
    public PageResponse<StudentResponse> getAllStudents(
            boolean includeInactive,
            int page,
            int size,
            String sortBy,
            String direction
    ) {

        validatePaginationParameters(page, size, direction);
        validateSortByParameter(sortBy);

        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Student> studentPage = includeInactive
                ? studentRepository.findAll(pageable)
                : studentRepository.findAllByActiveTrue(pageable);

        List<StudentResponse> content = studentPage.getContent()
                .stream()
                .map(studentMapper::toResponse)
                .toList();

        return new PageResponse<>(
                content,
                studentPage.getNumber(),
                studentPage.getSize(),
                studentPage.getTotalElements(),
                studentPage.getTotalPages(),
                studentPage.isFirst(),
                studentPage.isLast()
        );

    }

    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = findActiveStudentById(id);
        return studentMapper.toResponse(student);
    }

    public StudentResponse updateStudent(Long id, StudentUpdateRequest request) {
        Student student = findActiveStudentById(id);
        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new StudentAlreadyExistsException(request.email());
        }
        Department department = departmentRepository.findByIdAndActiveTrue(request.departmentId()).orElseThrow(
                () -> new DepartmentNotFoundException(request.departmentId())
        );

        studentMapper.updateStudentFromRequest(student, request);
        student.setDepartment(department);
        return studentMapper.toResponse(student);
    }

    public void deleteStudent(Long id) {
        Student student = findActiveStudentById(id);
        student.setActive(false);
    }

    private Student findActiveStudentById(Long id) {
        Student student = studentRepository.findByIdAndActiveTrue(id).orElseThrow(
                () -> new StudentNotFoundException(id)
        );
        if (!student.isActive()) {
            throw new StudentNotFoundException(id);

        }
        return student;
    }

    private void validatePaginationParameters(int page, int size, String direction) {
        if (page < 0) {
            throw new BadRequestException("Page number cannot be negative");
        }
        if (size <= 0) {
            throw new BadRequestException("Page size must be greater than zero");
        }
        if (size > 100) {
            throw new BadRequestException("Page size cannot be greater than 100");
        }
        if (!direction.equalsIgnoreCase("asc") && !direction.equalsIgnoreCase("desc")) {
            throw new BadRequestException("Direction must be either 'asc' or 'desc'");
        }
    }

    private void validateSortByParameter(String sortBy) {

        List<String> allowedSortFields = List.of("id", "firstName", "lastName", "email", "department", "createdAt");

        if (!allowedSortFields.contains(sortBy)) {
            throw new BadRequestException("Invalid sort by parameter. Allowed values: " + String.join(", ", allowedSortFields));
        }
    }

}

