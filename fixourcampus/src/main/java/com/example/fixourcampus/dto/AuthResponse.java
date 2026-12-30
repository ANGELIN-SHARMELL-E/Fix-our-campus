package com.example.fixourcampus.dto;

import com.example.fixourcampus.entity.User;

public record AuthResponse(

        String token,
        User user

) {
}