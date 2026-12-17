package com.citycompanion.user.dto;

import com.citycompanion.user.User;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserMeDto(
        UUID id,
        String name,
        String email,
        String role,
        String bio,
        String profileImage,
        String city,
        boolean locationConfigured,
        boolean notificationsEnabled,
        int notificationRadiusKm,
        Set<String> interests,
        Instant createdAt
) {
    public static UserMeDto from(User user) {
        return new UserMeDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getBio(),
                user.getProfileImage(),
                user.getCity(),
                user.hasLocation(),
                user.isNotificationsEnabled(),
                user.getNotificationRadiusKm(),
                user.getInterests(),
                user.getCreatedAt()
        );
    }
}
