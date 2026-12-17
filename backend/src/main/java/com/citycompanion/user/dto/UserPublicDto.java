package com.citycompanion.user.dto;

import com.citycompanion.user.User;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Public user representation. Deliberately omits private coordinates and email.
 */
public record UserPublicDto(
        UUID id,
        String name,
        String bio,
        String profileImage,
        String city,
        Set<String> interests,
        Instant memberSince
) {
    public static UserPublicDto from(User user) {
        return new UserPublicDto(
                user.getId(),
                user.getName(),
                user.getBio(),
                user.getProfileImage(),
                user.getCity(),
                user.getInterests(),
                user.getCreatedAt()
        );
    }
}
