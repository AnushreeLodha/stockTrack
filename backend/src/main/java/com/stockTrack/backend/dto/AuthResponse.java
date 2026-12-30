package com.stockTrack.backend.dto;

// auth user response

import com.stockTrack.backend.entity.Role;

public record AuthResponse(
        Long id,
        String fullName,
        String email,
        Role role
) {}
