package com.ecommerce.notificationservice.payload;

import com.ecommerce.notificationservice.enums.NotificationTypeEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificationRequest {


    @Email
    @NotBlank
    private String recipient;

    @NotBlank
    private String subject;

    @NotNull
    private NotificationTypeEnum notificationType;

    @NotNull
    private Long referenceId;

    private String customerName;

    private String orderNumber;

    private BigDecimal amount;

    private String paymentReference;

    private String transactionId;

    private String reason;
}
