package com.ecommerce.notificationservice.service;

import com.ecommerce.notificationservice.enums.NotificationStatusEnum;
import com.ecommerce.notificationservice.enums.NotificationTypeEnum;
import com.ecommerce.notificationservice.payload.NotificationRequest;
import com.ecommerce.notificationservice.payload.NotificationResponse;

import java.util.List;

public interface NotificationService {

    NotificationResponse sendNotification(NotificationRequest request);

    NotificationResponse getNotificationById(Long id);

    List<NotificationResponse> getAllNotifications();

    List<NotificationResponse> getNotificationsByRecipient(String recipient);

    List<NotificationResponse> getNotificationsByStatus(
            NotificationStatusEnum status);

    List<NotificationResponse> getNotificationsByType(
            NotificationTypeEnum notificationType);

    void resendNotification(Long notificationId);

    void deleteNotification(Long notificationId);
}
