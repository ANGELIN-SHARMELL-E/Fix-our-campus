package com.example.fixourcampus.dto;

import jakarta.validation.constraints.*;

public record CategoryRequest(

        @NotBlank
        @Size(max = 150)
        String name,

        @NotNull
        @Positive
        Long departmentId

) {
}