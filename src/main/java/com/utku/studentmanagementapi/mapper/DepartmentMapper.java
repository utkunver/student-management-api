package com.utku.studentmanagementapi.mapper;

import com.utku.studentmanagementapi.dto.response.DepartmentResponse;
import com.utku.studentmanagementapi.entity.Department;
import org.springframework.stereotype.Component;

@Component
public class DepartmentMapper {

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
