package com.utku.studentmanagementapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DepartmentCreateRequest(
        @NotBlank(message = "Department name is required")
        String name,

        @NotBlank(message = "Department code is required")
        @Pattern(

                regexp = "^[A-Za-z0-9]{2,10}$",
                message = "Department code must contain only letters and numbers and be between 2 and 10 characters"
        )
        String code
) {
}
