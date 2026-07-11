package com.utku.studentmanagementapi.mapper;

import com.utku.studentmanagementapi.dto.request.StudentCreateRequest;
import com.utku.studentmanagementapi.dto.request.StudentUpdateRequest;
import com.utku.studentmanagementapi.dto.response.StudentResponse;
import com.utku.studentmanagementapi.entity.Department;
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
                .build();
    }

    public StudentResponse toResponse(Student student) {

        Department department = student.getDepartment();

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
                department != null ? department.getId() : null,
                department != null ? department.getName() : null
        );
    }

    public void updateStudentFromRequest(Student student, StudentUpdateRequest request) {
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setEmail(request.email());
        student.setBirthDate(request.birthDate());
        student.setPhoneNumber(request.phoneNumber());
    }

}
