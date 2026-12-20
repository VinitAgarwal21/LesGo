package com.citycompanion.kafka;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "processed_events")
@IdClass(ProcessedEvent.Key.class)
public class ProcessedEvent {
    @Id
    @Column(name = "event_id")
    private UUID eventId;
    @Id
    @Column(name = "consumer_group", length = 128)
    private String consumerGroup;
    @Column(name = "event_type", nullable = false, length = 64)
    private String eventType;
    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;

    public UUID getEventId() { return eventId; }
    public void setEventId(UUID eventId) { this.eventId = eventId; }
    public String getConsumerGroup() { return consumerGroup; }
    public void setConsumerGroup(String consumerGroup) { this.consumerGroup = consumerGroup; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public Instant getProcessedAt() { return processedAt; }
    public void setProcessedAt(Instant processedAt) { this.processedAt = processedAt; }

    public static class Key implements Serializable {
        private UUID eventId;
        private String consumerGroup;
        public Key() {}
        public Key(UUID eventId, String consumerGroup) { this.eventId = eventId; this.consumerGroup = consumerGroup; }
        @Override public boolean equals(Object o) { if (!(o instanceof Key key)) return false; return Objects.equals(eventId, key.eventId) && Objects.equals(consumerGroup, key.consumerGroup); }
        @Override public int hashCode() { return Objects.hash(eventId, consumerGroup); }
    }
}
