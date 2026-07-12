package com.utku.studentmanagementapi.mapper;

import com.utku.studentmanagementapi.dto.request.DepartmentCreateRequest;
import com.utku.studentmanagementapi.dto.request.DepartmentUpdateRequest;
import com.utku.studentmanagementapi.dto.response.DepartmentResponse;
import com.utku.studentmanagementapi.entity.Department;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

public class DepartmentMapperTest {

    private final DepartmentMapper departmentMapper = new DepartmentMapper();

    @Test
    void toDepartment_shouldTrimNameAndNormalizeCode() {

        DepartmentCreateRequest request = new DepartmentCreateRequest(" Computer Engineering ",
                " ceng ");

        Department department = departmentMapper.toDepartment(request);

        assertThat(department.getName()).isEqualTo("Computer Engineering");
        assertThat(department.getCode()).isEqualTo("CENG");
    }

    @Test
    void updateDepartmentFromRequest_shouldTrimNameAndNormalizeCode() {
        Department department = Department.builder().name("Old Name").code("OLD").build();
        DepartmentUpdateRequest request = new DepartmentUpdateRequest(" Software Engineering ",
                " seng ");

        assertThat(department.getName()).isEqualTo("Old Name");
        assertThat(department.getCode()).isEqualTo("OLD");

        departmentMapper.updateDepartmentFromRequest(department, request);

        assertThat(department.getName()).isEqualTo("Software Engineering");
        assertThat(department.getCode()).isEqualTo("SENG");

    }

    @Test
    void toResponse_shouldMapDepartmentToDepartmentResponse() {

        LocalDateTime createdAt = LocalDateTime.of(2026, 7, 12, 10, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2026, 7, 12, 10, 0);

        Department department = Department.builder()
                .id(1L)
                .name("Computer Engineering")
                .code("CENG")
                .active(true)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();

        DepartmentResponse response = departmentMapper.toResponse(department);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.name()).isEqualTo("Computer Engineering");
        assertThat(response.code()).isEqualTo("CENG");
        assertThat(response.active()).isTrue();
        assertThat(response.createAt()).isEqualTo(createdAt);
        assertThat(response.updatedAt()).isEqualTo(updatedAt);


    }

}
