package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.enums.OrderStatusEnum;
import com.ecommerce.orderservice.enums.PaymentStatusEnum;
import com.ecommerce.orderservice.payload.OrderRequest;
import com.ecommerce.orderservice.payload.OrderResponse;
import com.ecommerce.orderservice.payload.PaymentResponse;

import java.util.List;

public interface OrderService {

    // Customer
    OrderResponse placeOrder(OrderRequest request, Long userId);

    OrderResponse getOrderById(Long orderId);

    List<OrderResponse> getOrdersByUser(Long userId);

    List<OrderResponse> getAllOrders(Long userId, String role);

    // Customer/Admin
    OrderResponse cancelOrder(Long orderId);

    // Admin
    OrderResponse updateOrderStatus(Long orderId, OrderStatusEnum orderStatus);

    // Admin
    OrderResponse updatePaymentStatus(Long orderId, PaymentStatusEnum paymentStatus);

    OrderResponse cancelAfterRefund(Long orderId);

    PaymentResponse initiatePayment(Long orderId, String paymentMethod);
}
