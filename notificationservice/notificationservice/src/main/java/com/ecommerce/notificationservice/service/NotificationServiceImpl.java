package com.ecommerce.notificationservice.service;

import com.ecommerce.notificationservice.entity.Notification;
import com.ecommerce.notificationservice.enums.NotificationStatusEnum;
import com.ecommerce.notificationservice.enums.NotificationTypeEnum;
import com.ecommerce.notificationservice.exception.NotificationNotFoundException;
import com.ecommerce.notificationservice.exception.NotificationSendingException;
import com.ecommerce.notificationservice.payload.NotificationRequest;
import com.ecommerce.notificationservice.payload.NotificationResponse;
import com.ecommerce.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService{

    private final NotificationRepository notificationRepository;
    private final MailService mailService;

    @Override
    @Transactional
    public NotificationResponse sendNotification(NotificationRequest request) {

        String html = mailService.generateEmailBody(request);

        Notification notification = Notification.builder()
                .recipient(request.getRecipient())
                .subject(request.getSubject())
                .message(html)
                .notificationType(request.getNotificationType())
                .referenceId(request.getReferenceId())
                .status(NotificationStatusEnum.PENDING)
                .build();

        notification = notificationRepository.save(notification);

        try {

            mailService.sendEmail(request.getRecipient(),
                    request.getSubject(),
                    html);

            notification.setStatus(NotificationStatusEnum.SENT);
            notification.setSentAt(LocalDateTime.now());

        } catch (Exception ex) {

            notification.setStatus(NotificationStatusEnum.FAILED);

            notificationRepository.save(notification);

            throw new NotificationSendingException(
                    "Failed to send notification : " + ex.getMessage());
        }

        Notification savedNotification =
                notificationRepository.save(notification);

        return mapToResponse(savedNotification);
    }

    private NotificationResponse mapToResponse(Notification notification) {

        return NotificationResponse.builder()
                .id(notification.getId())
                .recipient(notification.getRecipient())
                .subject(notification.getSubject())
                .notificationType(notification.getNotificationType())
                .status(notification.getStatus())
                .referenceId(notification.getReferenceId())
                .sentAt(notification.getSentAt())
                .createdAt(notification.getCreatedAt())
                .updatedAt(notification.getUpdatedAt())
                .build();
    }


    @Override
    @Transactional(readOnly = true)
    public NotificationResponse getNotificationById(Long id) {

        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() ->
                        new NotificationNotFoundException(
                                "Notification not found with id : " + id));

        return mapToResponse(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getAllNotifications() {

        return notificationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByRecipient(String recipient) {

        return notificationRepository.findByRecipient(recipient)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByStatus(
            NotificationStatusEnum status) {

        return notificationRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsByType(
            NotificationTypeEnum notificationType) {

        return notificationRepository.findByNotificationType(notificationType)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public void resendNotification(Long notificationId) {

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() ->
                        new NotificationNotFoundException(
                                "Notification not found with id : "
                                        + notificationId));

        NotificationRequest request = NotificationRequest.builder()
                .recipient(notification.getRecipient())
                .subject(notification.getSubject())
                .notificationType(notification.getNotificationType())
                .referenceId(notification.getReferenceId())
                .customerName(notification.getCustomerName())
                .orderNumber(notification.getOrderNumber())
                .amount(notification.getAmount())
                .paymentReference(notification.getPaymentReference())
                .transactionId(notification.getTransactionId())
                .reason(notification.getReason())
                .build();

        String html = mailService.generateEmailBody(request);

        try {

            mailService.sendEmail(request.getRecipient(),
                    request.getSubject(),
                    html
                    );

            notification.setStatus(NotificationStatusEnum.SENT);
            notification.setSentAt(LocalDateTime.now());

        } catch (Exception ex) {

            notification.setStatus(NotificationStatusEnum.FAILED);

            throw new NotificationSendingException(
                    "Failed to resend notification.");
        }

        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId) {

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() ->
                        new NotificationNotFoundException(
                                "Notification not found with id : "
                                        + notificationId));

        notificationRepository.delete(notification);
    }
}
