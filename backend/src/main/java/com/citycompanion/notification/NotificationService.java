package com.citycompanion.notification;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(NotificationRepository notificationRepository, SimpMessagingTemplate messagingTemplate) {
        this.notificationRepository = notificationRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public Notification create(UUID userId, UUID activityId, String type, String title, String message) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setActivityId(activityId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        Notification saved = notificationRepository.save(notification);
        messagingTemplate.convertAndSend("/topic/users/" + userId, saved);
        return saved;
    }
}
