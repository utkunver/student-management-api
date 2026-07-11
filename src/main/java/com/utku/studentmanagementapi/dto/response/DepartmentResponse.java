package com.utku.studentmanagementapi.dto.response;

import java.time.LocalDateTime;

public record DepartmentResponse(
        Long id,
        String name,
        String code,
        boolean active,
        LocalDateTime createAt,
        LocalDateTime updatedAt
) {
}
