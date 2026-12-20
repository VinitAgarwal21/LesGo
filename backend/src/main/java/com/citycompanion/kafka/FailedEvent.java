package com.citycompanion.kafka;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "failed_events")
public class FailedEvent {
    @Id
    private UUID id;
    @Column(name = "event_id") private UUID eventId;
    @Column(nullable = false, length = 128) private String topic;
    @Column(name = "dlq_topic", nullable = false, length = 160) private String dlqTopic;
    @Column(name = "partition_key", length = 128) private String partitionKey;
    @Column(name = "consumer_group", nullable = false, length = 128) private String consumerGroup;
    @Column(name = "event_type", length = 64) private String eventType;
    @Column(nullable = false, columnDefinition = "text") private String payload;
    @Column(name = "error_message", columnDefinition = "text") private String errorMessage;
    @Column(name = "retry_count", nullable = false) private int retryCount;
    @Column(nullable = false) private boolean replayed;
    @Column(name = "replayed_at") private Instant replayedAt;
    @Column(name = "failed_at", nullable = false) private Instant failedAt = Instant.now();

    public UUID getId() { return id; } public void setId(UUID id) { this.id = id; }
    public UUID getEventId() { return eventId; } public void setEventId(UUID eventId) { this.eventId = eventId; }
    public String getTopic() { return topic; } public void setTopic(String topic) { this.topic = topic; }
    public String getDlqTopic() { return dlqTopic; } public void setDlqTopic(String dlqTopic) { this.dlqTopic = dlqTopic; }
    public String getPartitionKey() { return partitionKey; } public void setPartitionKey(String partitionKey) { this.partitionKey = partitionKey; }
    public String getConsumerGroup() { return consumerGroup; } public void setConsumerGroup(String consumerGroup) { this.consumerGroup = consumerGroup; }
    public String getEventType() { return eventType; } public void setEventType(String eventType) { this.eventType = eventType; }
    public String getPayload() { return payload; } public void setPayload(String payload) { this.payload = payload; }
    public String getErrorMessage() { return errorMessage; } public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public boolean isReplayed() { return replayed; }
}
