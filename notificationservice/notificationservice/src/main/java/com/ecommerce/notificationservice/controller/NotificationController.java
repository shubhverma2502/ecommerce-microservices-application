package com.ecommerce.notificationservice.controller;

import com.ecommerce.notificationservice.enums.NotificationStatusEnum;
import com.ecommerce.notificationservice.enums.NotificationTypeEnum;
import com.ecommerce.notificationservice.payload.NotificationRequest;
import com.ecommerce.notificationservice.payload.NotificationResponse;
import com.ecommerce.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/send")
    public ResponseEntity<NotificationResponse> sendNotification(
            @RequestBody NotificationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(notificationService.sendNotification(request));
    }

    @GetMapping("/{notificationId}")
    public ResponseEntity<NotificationResponse> getNotificationById(
            @PathVariable Long notificationId) {

        return ResponseEntity.ok(
                notificationService.getNotificationById(notificationId));
    }

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getAllNotifications() {

        return ResponseEntity.ok(
                notificationService.getAllNotifications());
    }

    @GetMapping("/recipient/{recipient}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByRecipient(
            @PathVariable String recipient) {

        return ResponseEntity.ok(
                notificationService.getNotificationsByRecipient(recipient));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByStatus(
            @PathVariable NotificationStatusEnum status) {

        return ResponseEntity.ok(
                notificationService.getNotificationsByStatus(status));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByType(
            @PathVariable NotificationTypeEnum type) {

        return ResponseEntity.ok(
                notificationService.getNotificationsByType(type));
    }

    @PutMapping("/{notificationId}/resend")
    public ResponseEntity<String> resendNotification(
            @PathVariable Long notificationId) {

        notificationService.resendNotification(notificationId);

        return ResponseEntity.ok(
                "Notification resent successfully.");
    }

    @DeleteMapping("/{notificationId}")
    public ResponseEntity<String> deleteNotification(
            @PathVariable Long notificationId) {

        notificationService.deleteNotification(notificationId);

        return ResponseEntity.ok(
                "Notification deleted successfully.");
    }
}