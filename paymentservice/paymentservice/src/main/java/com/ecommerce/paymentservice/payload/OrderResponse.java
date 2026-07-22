package com.ecommerce.paymentservice.payload;


import com.ecommerce.paymentservice.enums.OrderStatusEnum;
import com.ecommerce.paymentservice.enums.PaymentStatusEnum;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderResponse {

    private Long id;

    private String orderNumber;

    private Long userId;

    private BigDecimal totalAmount;

    private OrderStatusEnum orderStatus;

    private PaymentStatusEnum paymentStatus;

    private String shippingAddress;

    private List<OrderItemResponse> items;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

