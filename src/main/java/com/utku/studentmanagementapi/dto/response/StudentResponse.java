package com.utku.studentmanagementapi.dto.response;

import java.time.LocalDate;

public record StudentResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        LocalDate birthDate,
        String department
) {

}
