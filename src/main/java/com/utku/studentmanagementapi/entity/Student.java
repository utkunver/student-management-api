package com.utku.studentmanagementapi.entity;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private LocalDate birthDate;

    private String phoneNumber;

    private boolean active;

    private LocalDate enrollmentDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String department;
}
