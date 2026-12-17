package com.citycompanion.activity;

import com.citycompanion.activity.dto.ActivityResponse;
import com.citycompanion.activity.dto.CreateActivityRequest;
import com.citycompanion.common.exception.BadRequestException;
import com.citycompanion.common.exception.ResourceNotFoundException;
import com.citycompanion.kafka.KafkaTopics;
import com.citycompanion.kafka.events.DomainEventPayloads;
import com.citycompanion.outbox.OutboxService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;
    private final OutboxService outboxService;

    public ActivityService(ActivityRepository activityRepository, OutboxService outboxService) {
        this.activityRepository = activityRepository;
        this.outboxService = outboxService;
    }

    @Transactional(readOnly = true)
    public List<ActivityResponse> listActive() {
        return activityRepository.findAllByStatusOrderByStartTimeAsc("ACTIVE").stream()
                .map(ActivityResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ActivityResponse get(UUID id) {
        return ActivityResponse.from(activityRepository.findById(id)
                .filter(activity -> "ACTIVE".equals(activity.getStatus()))
            .orElseThrow(() -> new ResourceNotFoundException("Activity not found")));
    }

    @Transactional
    public ActivityResponse create(UUID creatorId, CreateActivityRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BadRequestException("End time must be after start time");
        }

        Activity activity = new Activity();
        activity.setCreatorId(creatorId);
        activity.setTitle(request.title().trim());
        activity.setDescription(request.description().trim());
        activity.setCategory(request.category().trim().toUpperCase());
        activity.setCity(request.city() == null ? null : request.city().trim());
        activity.setLocationName(request.locationName().trim());
        activity.setLatitude(request.latitude());
        activity.setLongitude(request.longitude());
        activity.setStartTime(request.startTime());
        activity.setEndTime(request.endTime());
        activity.setMaxParticipants(request.maxParticipants());
        activity.setAvailableSlots(request.maxParticipants());

        Activity saved = activityRepository.saveAndFlush(activity);
        outboxService.recordEvent(
                "ACTIVITY", saved.getId(), "ACTIVITY_CREATED", 1, KafkaTopics.ACTIVITY_CREATED,
                saved.getId().toString(), new DomainEventPayloads.ActivityCreatedPayload(
                        saved.getId(), creatorId, saved.getTitle(), saved.getCategory(), saved.getCity(),
                        saved.getLocationName(), saved.getLatitude(), saved.getLongitude(), saved.getStartTime(),
                        saved.getEndTime(), saved.getMaxParticipants())
        );
        return ActivityResponse.from(saved);
    }
}