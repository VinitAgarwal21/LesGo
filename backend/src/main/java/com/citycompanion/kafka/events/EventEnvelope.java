package com.citycompanion.kafka.events;

import java.time.Instant;
import java.util.UUID;

/**
 * Standard event envelope shared across all Kafka topics.
 * Supports schema evolution via eventVersion.
 */
public record EventEnvelope<T>(
        UUID eventId,
        String eventType,
        int eventVersion,
        Instant timestamp,
        T payload
) {
    public static <T> EventEnvelope<T> of(String eventType, int version, T payload) {
        return new EventEnvelope<>(UUID.randomUUID(), eventType, version, Instant.now(), payload);
    }
}
