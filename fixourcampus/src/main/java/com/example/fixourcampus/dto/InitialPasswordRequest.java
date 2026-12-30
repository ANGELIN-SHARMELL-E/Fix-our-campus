package com.example.fixourcampus.dto;

import jakarta.validation.constraints.*;

public record InitialPasswordRequest(

        @NotBlank
        @Size(min = 8, max = 72)
        String password

) {
}