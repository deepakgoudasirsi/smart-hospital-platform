package com.smarthospital.auth.dto;

import com.smarthospital.common.enums.Role;
import java.util.Set;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long userId,
        String email,
        String fullName,
        Set<Role> roles
) {}
