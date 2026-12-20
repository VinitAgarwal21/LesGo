package com.citycompanion.notification;

import com.citycompanion.auth.UserPrincipal;
import com.citycompanion.common.exception.ForbiddenException;
import com.citycompanion.common.exception.ResourceNotFoundException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationRepository repository;

    public NotificationController(NotificationRepository repository) { this.repository = repository; }

    @GetMapping
    public List<Notification> list(@AuthenticationPrincipal UserPrincipal principal) {
        return repository.findByUserIdOrderByCreatedAtDesc(principal.userId());
    }

    @PatchMapping("/{id}/read")
    public Notification markRead(@AuthenticationPrincipal UserPrincipal principal, @PathVariable UUID id) {
        Notification notification = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUserId().equals(principal.userId())) {
            throw new ForbiddenException("You cannot modify this notification");
        }
        notification.setReadAt(Instant.now());
        return repository.save(notification);
    }
}
