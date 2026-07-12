package com.utku.studentmanagementapi.mapper;

import com.utku.studentmanagementapi.dto.request.DepartmentCreateRequest;
import com.utku.studentmanagementapi.dto.request.DepartmentUpdateRequest;
import com.utku.studentmanagementapi.dto.response.DepartmentResponse;
import com.utku.studentmanagementapi.entity.Department;
import org.springframework.stereotype.Component;

@Component
public class DepartmentMapper {


    public Department toDepartment(DepartmentCreateRequest request) {
        return Department.builder()
                .name(request.name().trim())
                .code(request.code().trim().toUpperCase())
                .build();
    }

    public void updateDepartmentFromRequest(Department department, DepartmentUpdateRequest request) {
        department.setName(request.name().trim());
        department.setCode(request.code().trim().toUpperCase());
    }

    public DepartmentResponse toResponse(Department department) {
        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getCode(),
                department.isActive(),
                department.getCreatedAt(),
                department.getUpdatedAt()
        );

    }
}
