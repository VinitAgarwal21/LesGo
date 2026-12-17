package com.citycompanion.kafka.events;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public final class DomainEventPayloads {

    private DomainEventPayloads() {}

    public record ActivityCreatedPayload(
            UUID activityId,
            UUID creatorId,
            String title,
            String category,
            String city,
            String locationName,
            double latitude,
            double longitude,
            Instant startTime,
            Instant endTime,
            int maxParticipants
    ) {}

    public record ActivityUpdatedPayload(
            UUID activityId,
            UUID creatorId,
            String title,
            String category,
            String status,
            int maxParticipants,
            int availableSlots
    ) {}

    public record ActivityCancelledPayload(
            UUID activityId,
            UUID creatorId,
            String title,
            String category
    ) {}

    public record JoinRequestedPayload(
            UUID joinRequestId,
            UUID activityId,
            UUID requesterId,
            UUID creatorId,
            String activityTitle,
            String category
    ) {}

    public record JoinDecisionPayload(
            UUID joinRequestId,
            UUID activityId,
            UUID requesterId,
            UUID creatorId,
            String activityTitle,
            String category,
            String decision,
            int availableSlots
    ) {}

    public record UserProfileUpdatedPayload(
            UUID userId,
            String name,
            String city,
            Set<String> interests
    ) {}

    public record UserLocationUpdatedPayload(
            UUID userId,
            String city,
            boolean locationConfigured
    ) {}
}
