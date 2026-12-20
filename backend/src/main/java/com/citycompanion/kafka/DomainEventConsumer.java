package com.citycompanion.kafka;

import com.citycompanion.notification.NotificationService;
import com.citycompanion.user.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class DomainEventConsumer {
    private static final String CONSUMER_GROUP = "lesgo-notification-matcher";

    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ProcessedEventRepository processedEvents;
    private final FailedEventRepository failedEvents;

    public DomainEventConsumer(ObjectMapper objectMapper, UserRepository userRepository,
                               NotificationService notificationService, KafkaTemplate<String, String> kafkaTemplate,
                               ProcessedEventRepository processedEvents, FailedEventRepository failedEvents) {
        this.objectMapper = objectMapper;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.kafkaTemplate = kafkaTemplate;
        this.processedEvents = processedEvents;
        this.failedEvents = failedEvents;
    }

    @KafkaListener(topics = KafkaTopics.ACTIVITY_CREATED, groupId = CONSUMER_GROUP,
                   concurrency = "${app.kafka.consumer-concurrency:3}")
    @Transactional
    public void onActivityCreated(String message) {
        UUID eventId = null;
        try {
            JsonNode envelope = objectMapper.readTree(message);
            eventId = UUID.fromString(envelope.path("eventId").asText());
            ProcessedEvent.Key key = new ProcessedEvent.Key(eventId, CONSUMER_GROUP);
            if (processedEvents.existsById(key)) return;

            JsonNode payload = envelope.path("payload");
            double latitude = payload.path("latitude").asDouble();
            double longitude = payload.path("longitude").asDouble();
            String title = payload.path("title").asText();
            UUID activityId = UUID.fromString(payload.path("activityId").asText());

            userRepository.findNear(latitude, longitude, 100000).stream()
                .filter(user -> user.isNotificationsEnabled() && user.hasLocation())
                .filter(user -> distanceKm(user.getLatitude(), user.getLongitude(), latitude, longitude)
                    <= user.getNotificationRadiusKm())
                .forEach(user -> notificationService.create(user.getId(), activityId, "ACTIVITY_NEARBY",
                    "New activity nearby", title + " is happening near you."));

            ProcessedEvent processed = new ProcessedEvent();
            processed.setEventId(eventId);
            processed.setConsumerGroup(CONSUMER_GROUP);
            processed.setEventType(envelope.path("eventType").asText("ACTIVITY_CREATED"));
            processed.setProcessedAt(Instant.now());
            processedEvents.save(processed);
        } catch (Exception exception) {
            FailedEvent failed = new FailedEvent();
            failed.setId(UUID.randomUUID());
            failed.setEventId(eventId);
            failed.setTopic(KafkaTopics.ACTIVITY_CREATED);
            failed.setDlqTopic(KafkaTopics.ACTIVITY_CREATED + ".dlq");
            failed.setConsumerGroup(CONSUMER_GROUP);
            failed.setEventType("ACTIVITY_CREATED");
            failed.setPayload(message);
            failed.setErrorMessage(exception.getMessage());
            failedEvents.save(failed);
            kafkaTemplate.send(KafkaTopics.ACTIVITY_CREATED + ".dlq", "notification-matcher", message);
        }
    }

    private static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double earthRadiusKm = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
            * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return earthRadiusKm * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
