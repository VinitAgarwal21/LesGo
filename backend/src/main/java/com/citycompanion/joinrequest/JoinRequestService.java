package com.citycompanion.joinrequest;

import com.citycompanion.activity.Activity;
import com.citycompanion.activity.ActivityRepository;
import com.citycompanion.common.exception.BadRequestException;
import com.citycompanion.common.exception.ConflictException;
import com.citycompanion.common.exception.ForbiddenException;
import com.citycompanion.common.exception.ResourceNotFoundException;
import com.citycompanion.kafka.KafkaTopics;
import com.citycompanion.kafka.events.DomainEventPayloads;
import com.citycompanion.joinrequest.dto.CreateJoinRequest;
import com.citycompanion.joinrequest.dto.JoinRequestResponse;
import com.citycompanion.outbox.OutboxService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class JoinRequestService {

    private final ActivityRepository activityRepository;
    private final JoinRequestRepository joinRequestRepository;
    private final OutboxService outboxService;

    public JoinRequestService(ActivityRepository activityRepository, JoinRequestRepository joinRequestRepository, OutboxService outboxService) {
        this.activityRepository = activityRepository;
        this.joinRequestRepository = joinRequestRepository;
        this.outboxService = outboxService;
    }

    @Transactional
    public JoinRequestResponse request(UUID activityId, UUID requesterId, CreateJoinRequest input) {
        Activity activity = activityRepository.findByIdForUpdate(activityId)
                .filter(item -> "ACTIVE".equals(item.getStatus()))
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found"));
        if (activity.getCreatorId().equals(requesterId)) {
            throw new BadRequestException("You cannot join your own activity");
        }
        if (activity.getAvailableSlots() < 1) {
            throw new ConflictException("This activity is full");
        }
        if (joinRequestRepository.existsByActivityIdAndRequesterId(activityId, requesterId)) {
            throw new ConflictException("You already requested to join this activity");
        }

        JoinRequest request = new JoinRequest();
        request.setActivityId(activityId);
        request.setRequesterId(requesterId);
        request.setMessage(input.message());
        JoinRequest saved = joinRequestRepository.saveAndFlush(request);
        outboxService.recordEvent("JOIN_REQUEST", saved.getId(), "JOIN_REQUESTED", 1, KafkaTopics.JOIN_REQUESTED,
                activityId.toString(), new DomainEventPayloads.JoinRequestedPayload(saved.getId(), activityId,
                        requesterId, activity.getCreatorId(), activity.getTitle(), activity.getCategory()));
        return JoinRequestResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<JoinRequestResponse> listForCreator(UUID activityId, UUID creatorId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found"));
        if (!activity.getCreatorId().equals(creatorId)) throw new ForbiddenException("Only the activity creator can review requests");
        return joinRequestRepository.findAllByActivityIdOrderByCreatedAtAsc(activityId).stream()
                .map(JoinRequestResponse::from).toList();
    }

    @Transactional
    public JoinRequestResponse review(UUID requestId, UUID creatorId, String decision) {
        JoinRequest request = joinRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Join request not found"));
        Activity activity = activityRepository.findByIdForUpdate(request.getActivityId())
                .orElseThrow(() -> new ResourceNotFoundException("Activity not found"));
        if (!activity.getCreatorId().equals(creatorId)) throw new ForbiddenException("Only the activity creator can review requests");
        if (!"PENDING".equals(request.getStatus())) throw new ConflictException("This request has already been reviewed");

        String normalized = decision.trim().toUpperCase();
        if (!normalized.equals("APPROVE") && !normalized.equals("REJECT")) {
            throw new BadRequestException("Decision must be APPROVE or REJECT");
        }
        if (normalized.equals("APPROVE")) {
            if (activity.getAvailableSlots() < 1) throw new ConflictException("This activity is full");
            activity.decrementAvailableSlots();
            request.setStatus("APPROVED");
        } else {
            request.setStatus("REJECTED");
        }

        String topic = normalized.equals("APPROVE") ? KafkaTopics.JOIN_APPROVED : KafkaTopics.JOIN_REJECTED;
        outboxService.recordEvent("JOIN_REQUEST", request.getId(), "JOIN_" + request.getStatus(), 1, topic,
                activity.getId().toString(), new DomainEventPayloads.JoinDecisionPayload(request.getId(), activity.getId(),
                        request.getRequesterId(), creatorId, activity.getTitle(), activity.getCategory(), request.getStatus(),
                        activity.getAvailableSlots()));
        return JoinRequestResponse.from(request);
    }
}