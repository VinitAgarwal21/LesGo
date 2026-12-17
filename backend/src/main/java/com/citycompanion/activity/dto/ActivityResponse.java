package com.citycompanion.activity.dto;

import com.citycompanion.activity.Activity;

import java.time.Instant;
import java.util.UUID;

public record ActivityResponse(
        UUID id,
        UUID creatorId,
        String title,
        String description,
        String category,
        String city,
        String locationName,
        double latitude,
        double longitude,
        Instant startTime,
        Instant endTime,
        int maxParticipants,
        int availableSlots,
        String status,
        Instant createdAt
) {
    public static ActivityResponse from(Activity activity) {
        return new ActivityResponse(
                activity.getId(), activity.getCreatorId(), activity.getTitle(), activity.getDescription(),
                activity.getCategory(), activity.getCity(), activity.getLocationName(), activity.getLatitude(),
                activity.getLongitude(), activity.getStartTime(), activity.getEndTime(), activity.getMaxParticipants(),
                activity.getAvailableSlots(), activity.getStatus(), activity.getCreatedAt()
        );
    }
}