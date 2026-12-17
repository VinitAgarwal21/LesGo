package com.citycompanion.outbox;

import com.citycompanion.kafka.events.EventEnvelope;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OutboxService {

    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    public OutboxService(OutboxEventRepository outboxRepository, ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

    public <T> void recordEvent(
            String aggregateType,
            UUID aggregateId,
            String eventType,
            int eventVersion,
            String topic,
            String partitionKey,
            T payload
    ) {
        EventEnvelope<T> envelope = EventEnvelope.of(eventType, eventVersion, payload);
        String json;
        try {
            json = objectMapper.writeValueAsString(envelope);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize outbox event " + eventType, e);
        }

        OutboxEvent event = new OutboxEvent();
        event.setId(envelope.eventId());
        event.setAggregateType(aggregateType);
        event.setAggregateId(aggregateId);
        event.setEventType(eventType);
        event.setEventVersion(eventVersion);
        event.setTopic(topic);
        event.setPartitionKey(partitionKey);
        event.setPayload(json);
        event.setStatus(OutboxEvent.OutboxStatus.PENDING);
        outboxRepository.save(event);
    }
}
