package com.example.fixourcampus.dto;

import com.example.fixourcampus.entity.Role;

public record UserRequest(
        String name,
        String email,
        Role role,
        Long departmentId
) {
}