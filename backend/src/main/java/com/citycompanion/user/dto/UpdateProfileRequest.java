package com.citycompanion.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 120, message = "Name must be between 2 and 120 characters")
        String name,

        @Size(max = 500, message = "Bio cannot exceed 500 characters")
        String bio,

        @Size(max = 120, message = "City cannot exceed 120 characters")
        String city,

        @Size(max = 512, message = "Profile image URL cannot exceed 512 characters")
        String profileImage,

        Boolean notificationsEnabled,

        @Min(value = 1, message = "Notification radius must be at least 1 km")
        @Max(value = 100, message = "Notification radius cannot exceed 100 km")
        Integer notificationRadiusKm
) {}
