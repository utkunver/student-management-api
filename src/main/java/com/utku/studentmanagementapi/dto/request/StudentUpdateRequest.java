package com.utku.studentmanagementapi.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record StudentUpdateRequest(
        @NotNull(message = "First name is required ")
        String firstName,
        @NotNull(message = "Last name is required ")
        String lastName,
        @Email(message = "Email is not valid")
        String email,
        @NotNull(message = "Birth date is required ")
        @Past(message = "Birth date must be in the past")
        LocalDate birthDate,
        @NotNull(message = "Phone number is required ")
        @Pattern(
                regexp = "^[0-9]{10,15}$",
                message = "Phone number must contain only digits and be between 10 and 15 characters"
        )
        String phoneNumber,
        @NotNull(message = "Department id is required ")
        Long departmentId
) {
}
