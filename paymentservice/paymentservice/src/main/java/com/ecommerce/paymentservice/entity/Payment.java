package com.ecommerce.paymentservice.entity;

import com.ecommerce.paymentservice.enums.PaymentMethodEnum;
import com.ecommerce.paymentservice.enums.PaymentStatusEnum;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_reference",
            nullable = false,
            unique = true,
            length = 100)
    private String paymentReference;

    @Column(name = "order_id",
            nullable = false,
            unique = true)
    private Long orderId;

    @Column(name = "user_id",
            nullable = false)
    private Long userId;

    @Column(nullable = false,
            precision = 12,
            scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method",
            nullable = false)
    private PaymentMethodEnum paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status",
            nullable = false)
    private PaymentStatusEnum paymentStatus;

    @Column(name = "transaction_id",
            unique = true)
    private String transactionId;

    @Column(name = "gateway_response",
            columnDefinition = "TEXT")
    private String gatewayResponse;

    @Column(name = "created_at",
            nullable = false,
            updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {

        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();

        if (paymentStatus == null) {
            paymentStatus = PaymentStatusEnum.PENDING;
        }
    }

    @PreUpdate
    public void preUpdate() {

        updatedAt = LocalDateTime.now();
    }
}