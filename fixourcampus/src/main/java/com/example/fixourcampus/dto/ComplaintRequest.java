package com.example.fixourcampus.dto;

import jakarta.validation.constraints.*;

public record ComplaintRequest(

        @NotBlank
        @Size(max = 200)
        String title,

        @NotBlank
        @Size(max = 2000)
        String description,

        @NotBlank
        @Size(max = 200)
        String location,

        @NotNull
        @Positive
        Long studentId,

        @NotNull
        @Positive
        Long categoryId

) {
}