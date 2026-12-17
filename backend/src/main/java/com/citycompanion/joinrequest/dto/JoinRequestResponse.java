package com.citycompanion.joinrequest.dto;

import com.citycompanion.joinrequest.JoinRequest;

import java.time.Instant;
import java.util.UUID;

public record JoinRequestResponse(UUID id, UUID activityId, UUID requesterId, String message, String status, Instant createdAt) {
    public static JoinRequestResponse from(JoinRequest request) {
        return new JoinRequestResponse(request.getId(), request.getActivityId(), request.getRequesterId(),
                request.getMessage(), request.getStatus(), request.getCreatedAt());
    }
}