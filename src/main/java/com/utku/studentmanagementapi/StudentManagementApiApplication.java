package com.utku.studentmanagementapi;

import com.utku.studentmanagementapi.dto.request.StudentCreateRequest;
import com.utku.studentmanagementapi.exception.StudentAlreadyExistsException;
import com.utku.studentmanagementapi.service.StudentService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@SpringBootApplication
public class StudentManagementApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementApiApplication.class, args);
    }

    @Bean
    CommandLineRunner seedStudents(ObjectMapper objectMapper, StudentService studentService) {
        return args -> {
            ClassPathResource resource = new ClassPathResource("data/students.json");
            List<StudentCreateRequest> students = objectMapper.readValue(
                    resource.getInputStream(),
                    new TypeReference<>() {
                    }
            );

            students.forEach(student -> {
                try {
                    studentService.createStudent(student);
                } catch (StudentAlreadyExistsException ignored) {
                }
            });
        };
    }

}
