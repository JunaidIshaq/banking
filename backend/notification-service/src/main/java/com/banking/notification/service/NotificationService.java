package com.banking.notification.service;

import com.banking.notification.entity.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service @RequiredArgsConstructor @Slf4j
public class NotificationService {
    public Notification sendNotification(UUID userId, String type, String channel, String recipient, String subject, String message) {
        log.info("Sending {} notification via {} to user {}", type, channel, userId);
        return Notification.builder()
                .userId(userId)
                .type(type)
                .channel(channel)
                .recipient(recipient)
                .subject(subject)
                .message(message)
                .status("SENT")
                .sentAt(LocalDateTime.now())
                .build();
    }
}
