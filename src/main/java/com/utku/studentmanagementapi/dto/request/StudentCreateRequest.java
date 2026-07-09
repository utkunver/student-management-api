package com.utku.studentmanagementapi.dto.request;

import java.time.LocalDate;

public record StudentCreateRequest(
        String firstName,
        String lastName,
        String email,
        LocalDate birthDate,
        String phoneNumber,
        String department
) {
}
