package com.citycompanion.joinrequest;

import com.citycompanion.auth.UserPrincipal;
import com.citycompanion.joinrequest.dto.CreateJoinRequest;
import com.citycompanion.joinrequest.dto.JoinRequestResponse;
import com.citycompanion.joinrequest.dto.ReviewJoinRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
public class JoinRequestController {

    private final JoinRequestService joinRequestService;

    public JoinRequestController(JoinRequestService joinRequestService) {
        this.joinRequestService = joinRequestService;
    }

    @PostMapping("/api/events/{activityId}/join-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public JoinRequestResponse request(@PathVariable UUID activityId, @AuthenticationPrincipal UserPrincipal principal,
                                       @Valid @RequestBody CreateJoinRequest input) {
        return joinRequestService.request(activityId, principal.userId(), input);
    }

    @GetMapping("/api/events/{activityId}/join-requests")
    public List<JoinRequestResponse> list(@PathVariable UUID activityId, @AuthenticationPrincipal UserPrincipal principal) {
        return joinRequestService.listForCreator(activityId, principal.userId());
    }

    @PatchMapping("/api/join-requests/{requestId}")
    public JoinRequestResponse review(@PathVariable UUID requestId, @AuthenticationPrincipal UserPrincipal principal,
                                     @Valid @RequestBody ReviewJoinRequest input) {
        return joinRequestService.review(requestId, principal.userId(), input.decision());
    }
}