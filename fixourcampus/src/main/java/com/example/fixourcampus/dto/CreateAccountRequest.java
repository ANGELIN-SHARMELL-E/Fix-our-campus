package com.example.fixourcampus.dto;

import jakarta.validation.constraints.*;

public record CreateAccountRequest(

        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        @Email
        @Size(max = 200)
        String email,

        @NotBlank
        @Size(min = 8, max = 72)
        String password,

        @NotBlank
        @Pattern(regexp = "STUDENT|STAFF|ADMIN")
        String role,

        @Positive
        Long departmentId

) {
}