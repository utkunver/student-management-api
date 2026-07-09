package com.utku.studentmanagementapi.mapper;

import com.utku.studentmanagementapi.dto.request.StudentCreateRequest;
import com.utku.studentmanagementapi.dto.response.StudentResponse;
import com.utku.studentmanagementapi.entity.Student;
import org.springframework.stereotype.Component;

@Component
public class StudentMapper {
    public Student toStudent(StudentCreateRequest request) {
        return Student.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .birthDate(request.birthDate())
                .phoneNumber(request.phoneNumber())
                .department(request.department())
                .build();
    }

    public StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getBirthDate(),
                student.getPhoneNumber(),
                student.isActive(),
                student.getEnrollmentDate(),
                student.getCreatedAt(),
                student.getUpdatedAt(),
                student.getDepartment()
        );
    }
}
