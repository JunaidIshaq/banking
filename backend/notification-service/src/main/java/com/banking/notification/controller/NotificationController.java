package com.banking.notification.controller;

import com.banking.notification.entity.Notification;
import com.banking.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController @RequestMapping("/api/notifications") @RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping public ResponseEntity<Notification> send(@RequestBody Map<String, String> req, @RequestHeader("X-User-Id") UUID userId) {
        return ResponseEntity.ok(notificationService.sendNotification(userId, req.get("type"), req.get("channel"), req.get("recipient"), req.get("subject"), req.get("message")));
    }
}
