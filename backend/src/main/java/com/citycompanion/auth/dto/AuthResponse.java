package com.citycompanion.auth.dto;

import com.citycompanion.user.dto.UserMeDto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds,
        UserMeDto user
) {}
