package com.citycompanion.joinrequest;

import com.citycompanion.activity.Activity;
import com.citycompanion.activity.ActivityRepository;
import com.citycompanion.common.exception.ConflictException;
import com.citycompanion.joinrequest.dto.JoinRequestResponse;
import com.citycompanion.outbox.OutboxService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JoinRequestServiceTest {

    @Mock
    private ActivityRepository activityRepository;

    @Mock
    private JoinRequestRepository joinRequestRepository;

    @Mock
    private OutboxService outboxService;

    @InjectMocks
    private JoinRequestService joinRequestService;

    @Test
    void approvingRequestConsumesExactlyOneAvailableSlot() {
        UUID requestId = UUID.randomUUID();
        UUID activityId = UUID.randomUUID();
        UUID creatorId = UUID.randomUUID();
        JoinRequest request = pendingRequest(requestId, activityId);
        Activity activity = activeActivity(activityId, creatorId, 1);
        when(joinRequestRepository.findById(requestId)).thenReturn(Optional.of(request));
        when(activityRepository.findByIdForUpdate(activityId)).thenReturn(Optional.of(activity));

        JoinRequestResponse response = joinRequestService.review(requestId, creatorId, "APPROVE");

        assertEquals("APPROVED", response.status());
        assertEquals(0, activity.getAvailableSlots());
        verify(outboxService).recordEvent(
                org.mockito.ArgumentMatchers.eq("JOIN_REQUEST"),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.eq("JOIN_APPROVED"),
                org.mockito.ArgumentMatchers.eq(1),
                org.mockito.ArgumentMatchers.eq("join.approved"),
                org.mockito.ArgumentMatchers.eq(activityId.toString()),
                org.mockito.ArgumentMatchers.any()
        );
    }

    @Test
    void approvalCannotOverbookAFullActivity() {
        UUID requestId = UUID.randomUUID();
        UUID activityId = UUID.randomUUID();
        UUID creatorId = UUID.randomUUID();
        JoinRequest request = pendingRequest(requestId, activityId);
        Activity activity = activeActivity(activityId, creatorId, 0);
        when(joinRequestRepository.findById(requestId)).thenReturn(Optional.of(request));
        when(activityRepository.findByIdForUpdate(activityId)).thenReturn(Optional.of(activity));

        assertThrows(ConflictException.class, () -> joinRequestService.review(requestId, creatorId, "APPROVE"));

        assertEquals("PENDING", request.getStatus());
        assertEquals(0, activity.getAvailableSlots());
        verify(outboxService, never()).recordEvent(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any()
        );
    }

    private JoinRequest pendingRequest(UUID requestId, UUID activityId) {
        JoinRequest request = new JoinRequest();
        request.setId(requestId);
        request.setActivityId(activityId);
        request.setRequesterId(UUID.randomUUID());
        return request;
    }

    private Activity activeActivity(UUID activityId, UUID creatorId, int availableSlots) {
        Activity activity = new Activity();
        activity.setId(activityId);
        activity.setCreatorId(creatorId);
        activity.setTitle("Test walk");
        activity.setCategory("OUTDOORS");
        activity.setAvailableSlots(availableSlots);
        return activity;
    }
}