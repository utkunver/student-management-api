package com.utku.studentmanagementapi.service;

import com.utku.studentmanagementapi.dto.request.StudentCreateRequest;
import com.utku.studentmanagementapi.dto.response.StudentResponse;
import com.utku.studentmanagementapi.entity.Student;
import com.utku.studentmanagementapi.expection.StudentNotFoundException;
import com.utku.studentmanagementapi.mapper.StudentMapper;
import com.utku.studentmanagementapi.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
        Student student = studentMapper.toStudent(request);
        LocalDateTime now = LocalDateTime.now();
        student.setActive(true);
        student.setEnrollmentDate(LocalDate.now());
        student.setCreatedAt(now);
        student.setUpdatedAt(now);
        Student savedStudent = studentRepository.save(student);
        return studentMapper.toResponse(savedStudent);
    }

    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id).orElseThrow(
                () -> new StudentNotFoundException(id)
        );
        return studentMapper.toResponse(student);
    }

}
