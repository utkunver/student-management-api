package com.utku.studentmanagementapi.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record StudentResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        LocalDate birthDate,
        String phoneNumber,
        boolean active,
        LocalDate enrollmentDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long departmentId,
        String departmentName
) {

}
