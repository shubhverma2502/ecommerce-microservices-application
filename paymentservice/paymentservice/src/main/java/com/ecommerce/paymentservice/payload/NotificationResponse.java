package com.ecommerce.paymentservice.payload;


import com.ecommerce.paymentservice.enums.NotificationStatusEnum;
import com.ecommerce.paymentservice.enums.NotificationTypeEnum;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationResponse {

    private Long id;

    private String recipient;

    private String subject;

    private String message;

    private NotificationTypeEnum notificationType;

    private NotificationStatusEnum status;

    private Long referenceId;

    private LocalDateTime sentAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}