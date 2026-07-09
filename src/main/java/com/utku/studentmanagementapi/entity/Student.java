package com.utku.studentmanagementapi.entity;

import lombok.*;

import java.time.LocalDate;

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
    private boolean isActive;
    private LocalDate enrollmentDate;
    private LocalDate createdAt;
    private LocalDate updatedAt;
    private String department;
}
