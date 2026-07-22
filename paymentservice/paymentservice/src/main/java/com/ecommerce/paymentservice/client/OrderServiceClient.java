package com.ecommerce.paymentservice.client;

import com.ecommerce.paymentservice.config.FeignClientConfig;
import com.ecommerce.paymentservice.enums.OrderStatusEnum;
import com.ecommerce.paymentservice.payload.OrderResponse;
import com.ecommerce.paymentservice.enums.PaymentStatusEnum;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(
        name = "order-service",
        url = "${order.service.url}",
        configuration = FeignClientConfig.class
)
public interface OrderServiceClient {

    @GetMapping("/api/orders/{orderId}")
    OrderResponse getOrderById(@PathVariable Long orderId);

    @PutMapping("/api/orders/{orderId}/payment-status")
    OrderResponse updatePaymentStatus(
            @PathVariable Long orderId,
            @RequestParam("paymentStatus") PaymentStatusEnum paymentStatus);

    @PutMapping("/api/orders/{orderId}/order-status")
    OrderResponse updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam("orderStatus") OrderStatusEnum orderStatus);

    @PutMapping("/api/orders/{orderId}/cancel-after-refund")
    OrderResponse cancelAfterRefund(
            @PathVariable Long orderId);
}
