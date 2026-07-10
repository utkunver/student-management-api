package com.utku.studentmanagementapi.service;

import com.utku.studentmanagementapi.dto.request.StudentCreateRequest;
import com.utku.studentmanagementapi.dto.request.StudentUpdateRequest;
import com.utku.studentmanagementapi.dto.response.PageResponse;
import com.utku.studentmanagementapi.dto.response.StudentResponse;
import com.utku.studentmanagementapi.entity.Student;
import com.utku.studentmanagementapi.exception.BadRequestException;
import com.utku.studentmanagementapi.exception.StudentAlreadyExistsException;
import com.utku.studentmanagementapi.exception.StudentNotFoundException;
import com.utku.studentmanagementapi.mapper.StudentMapper;
import com.utku.studentmanagementapi.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;


    public StudentService(StudentRepository studentRepository, StudentMapper studentMapper) {
        this.studentRepository = studentRepository;
        this.studentMapper = studentMapper;
    }

    public StudentResponse createStudent(StudentCreateRequest request) {

        if (studentRepository.existsByEmailIgnoreCase(request.email())) {
            throw new StudentAlreadyExistsException(request.email());
        }

        Student student = studentMapper.toStudent(request);

        LocalDateTime now = LocalDateTime.now();

        student.setActive(true);
        student.setEnrollmentDate(LocalDate.now());
        student.setCreatedAt(now);
        student.setUpdatedAt(now);

        Student savedStudent = studentRepository.save(student);

        return studentMapper.toResponse(savedStudent);
    }

    private Comparator<Student> getStudentComparator(String sortBy) {
        return switch (sortBy) {
            case "id" -> Comparator.comparing(Student::getId);
            case "firstName" -> Comparator.comparing(Student::getFirstName, String.CASE_INSENSITIVE_ORDER);
            case "lastName" -> Comparator.comparing(Student::getLastName, String.CASE_INSENSITIVE_ORDER);
            case "email" -> Comparator.comparing(Student::getEmail, String.CASE_INSENSITIVE_ORDER);
            case "department" -> Comparator.comparing(Student::getDepartment, String.CASE_INSENSITIVE_ORDER);
            case "createAt" -> Comparator.comparing(Student::getCreatedAt);
            default -> throw new IllegalArgumentException("Invalid sort by parameter: " + sortBy);
        };
    }

    public PageResponse<StudentResponse> getAllStudents(
            boolean includeInactive,
            int page,
            int size,
            String sortBy,
            String direction
    ) {

        validatePaginationParameters(page, size, direction);
        validateSortByParameter(sortBy);

        List<Student> students = includeInactive
                ? studentRepository.findAll()
                : studentRepository.findAllByActiveTrue();

        Comparator<Student> comparator = getStudentComparator(sortBy);

        if ("desc".equalsIgnoreCase(direction)) {
            comparator = comparator.reversed();
        }

        List<Student> sortedStudents = students.stream()
                .sorted(comparator)
                .toList();


        int totalElements = sortedStudents.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, totalElements);
        List<StudentResponse> content;

        if (fromIndex < totalElements) {
            content = sortedStudents.subList(fromIndex, toIndex)
                    .stream()
                    .map(studentMapper::toResponse)
                    .toList();
        } else {
            content = List.of();
        }


        return new PageResponse<>(
                content,
                page,
                size,
                totalElements,
                totalPages,
                page == 0,
                page >= totalPages - 1
        );

    }

    public StudentResponse getStudentById(Long id) {
        Student student = findActiveStudentById(id);
        return studentMapper.toResponse(student);
    }

    public StudentResponse updateStudent(Long id, StudentUpdateRequest request) {
        Student student = findActiveStudentById(id);

        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new StudentAlreadyExistsException(request.email());
        }
        studentMapper.updateStudentFromRequest(student, request);
        student.setUpdatedAt(LocalDateTime.now());
        Student updatedStudent = studentRepository.save(student);
        return studentMapper.toResponse(updatedStudent);
    }

    public void deleteStudent(Long id) {
        Student student = findActiveStudentById(id);
        student.setActive(false);


        studentRepository.save(student);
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

        List<String> allowedSortFields = List.of("id", "firstName", "lastName", "email", "department", "createAt");

        if (!allowedSortFields.contains(sortBy)) {
            throw new BadRequestException("Invalid sort by parameter. Allowed values: " + String.join(", ", allowedSortFields));
        }
    }

}

