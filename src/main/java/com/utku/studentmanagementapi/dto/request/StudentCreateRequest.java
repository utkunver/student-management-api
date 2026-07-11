package com.utku.studentmanagementapi.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record StudentCreateRequest(
        @NotBlank(message = "First name is required ")
        String firstName,
        @NotBlank(message = "Last name is required ")
        String lastName,
        @NotBlank(message = "Email is required ")
        @Email(message = "Email is not valid")
        String email,
        @NotNull(message = "Birth date is required ")
        @Past(message = "Birth date must be in the past")
        LocalDate birthDate,
        @Pattern(
                regexp = "^[0-9]{10,15}$",
                message = "Phone number must contain only digits and be between 10 and 15 characters"
        )
        String phoneNumber,
        @NotNull(message = "Department id is required ")
        Long departmentId
) {
}
