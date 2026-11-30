package com.ecommerce.orderservice.payload;

import com.ecommerce.orderservice.enums.PaymentMethodEnum;
import com.ecommerce.orderservice.enums.PaymentStatusEnum;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {

    private Long id;

    private String paymentReference;

    private Long orderId;

    private Long userId;

    private BigDecimal amount;

    private PaymentMethodEnum paymentMethod;

    private PaymentStatusEnum paymentStatus;

    private String transactionId;

    private String gatewayResponse;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
