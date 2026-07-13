package com.utku.studentmanagementapi.entity;

import com.utku.studentmanagementapi.repository.DepartmentRepository;
import com.utku.studentmanagementapi.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class EntityLifecycleJpaIntegrationTest {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Test
    void departmentLifecycle_shouldPopulateAndUpdateAuditFields_whenPersistedByJpa() throws Exception {
        Department department = Department.builder()
                .name("Lifecycle Department")
                .code(uniqueDepartmentCode())
                .active(true)
                .build();

        Department savedDepartment = departmentRepository.saveAndFlush(department);
        LocalDateTime createdAt = savedDepartment.getCreatedAt();
        LocalDateTime firstUpdatedAt = savedDepartment.getUpdatedAt();

        assertThat(createdAt).isNotNull();
        assertThat(firstUpdatedAt).isNotNull();

        Thread.sleep(5);
        savedDepartment.setName("Lifecycle Department Updated");
        Department updatedDepartment = departmentRepository.saveAndFlush(savedDepartment);

        assertThat(updatedDepartment.getCreatedAt()).isEqualTo(createdAt);
        assertThat(updatedDepartment.getUpdatedAt()).isAfter(firstUpdatedAt);
    }

    @Test
    void studentLifecycle_shouldPopulateAndUpdateAuditFields_whenPersistedByJpa() throws Exception {
        Department department = departmentRepository.saveAndFlush(Department.builder()
                .name("Lifecycle Student Department")
                .code(uniqueDepartmentCode())
                .active(true)
                .build());
        Student student = Student.builder()
                .firstName("John")
                .lastName("Doe")
                .email("lifecycle-" + System.nanoTime() + "@example.com")
                .birthDate(LocalDate.of(2000, 1, 15))
                .phoneNumber("5551234567")
                .active(true)
                .enrollmentDate(LocalDate.now())
                .department(department)
                .build();

        Student savedStudent = studentRepository.saveAndFlush(student);
        LocalDateTime createdAt = savedStudent.getCreatedAt();
        LocalDateTime firstUpdatedAt = savedStudent.getUpdatedAt();

        assertThat(createdAt).isNotNull();
        assertThat(firstUpdatedAt).isNotNull();

        Thread.sleep(5);
        savedStudent.setFirstName("Jane");
        Student updatedStudent = studentRepository.saveAndFlush(savedStudent);

        assertThat(updatedStudent.getCreatedAt()).isEqualTo(createdAt);
        assertThat(updatedStudent.getUpdatedAt()).isAfter(firstUpdatedAt);
    }

    private static String uniqueDepartmentCode() {
        long value = Math.abs(System.nanoTime() % 1_000_000_000L);
        return "L" + value;
    }
}
