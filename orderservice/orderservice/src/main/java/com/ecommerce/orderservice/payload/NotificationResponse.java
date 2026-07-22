package com.ecommerce.orderservice.payload;


import com.ecommerce.orderservice.enums.NotificationStatusEnum;
import com.ecommerce.orderservice.enums.NotificationTypeEnum;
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