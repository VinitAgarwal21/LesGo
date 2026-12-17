package com.citycompanion.auth;

import java.util.UUID;

public record UserPrincipal(
        UUID userId,
        String email,
        String role
) {}
