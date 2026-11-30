package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.AuthServiceClient;
import com.ecommerce.orderservice.client.NotificationServiceClient;
import com.ecommerce.orderservice.client.PaymentServiceClient;
import com.ecommerce.orderservice.client.ProductServiceClient;
import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.entity.OrderItem;
import com.ecommerce.orderservice.enums.*;
import com.ecommerce.orderservice.exception.OrderNotFoundException;
import com.ecommerce.orderservice.payload.*;
import com.ecommerce.orderservice.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;
    private final AuthServiceClient authServiceClient;
    private final NotificationServiceClient notificationServiceClient;
    private final PaymentServiceClient paymentServiceClient;

    public OrderServiceImpl(OrderRepository orderRepository, ProductServiceClient productServiceClient, AuthServiceClient authServiceClient, NotificationServiceClient notificationServiceClient, PaymentServiceClient paymentServiceClient) {
        this.orderRepository = orderRepository;
        this.productServiceClient = productServiceClient;
        this.authServiceClient = authServiceClient;
        this.notificationServiceClient = notificationServiceClient;
        this.paymentServiceClient = paymentServiceClient;
    }

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    private String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis();
    }

    @Override
    public OrderResponse placeOrder(OrderRequest request, Long userId) {
        Order order = new Order();

        order.setOrderNumber(generateOrderNumber());
        order.setUserId(userId);
        order.setShippingAddress(request.getShippingAddress());
        order.setOrderStatus(OrderStatusEnum.PENDING);
        order.setPaymentStatus(PaymentStatusEnum.PENDING);

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemRequest item : request.getItems()) {
            ProductResponse product =
                    productServiceClient.getProductById(item.getProductId());

            if (product.getStatus() != ProductStatusEnum.ACTIVE) {
                throw new RuntimeException("Product is inactive");  //change with custom exception
            }

            if (product.getAvailableQuantity() < item.getQuantity()) {
                throw new RuntimeException("Product out of stock");  //change with custom exception
            }

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            totalAmount = totalAmount.add(subtotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantity(item.getQuantity())
                    .price(product.getPrice())
                    .subtotal(subtotal)
                    .build();

            orderItems.add(orderItem);

            InventoryRequest inventoryRequest =
                    InventoryRequest.builder()
                            .quantity(item.getQuantity())
                            .build();

            productServiceClient.deductInventory(
                    product.getId(),
                    inventoryRequest
            );

            order.setOrderItems(orderItems);

            order.setTotalAmount(totalAmount);

        }
        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

    private OrderResponse mapToResponse(Order order) {

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .userId(order.getUserId())
                .totalAmount(order.getTotalAmount())
                .orderStatus(order.getOrderStatus())
                .paymentStatus(order.getPaymentStatus())
                .shippingAddress(order.getShippingAddress())
                .items(order.getOrderItems()
                        .stream()
                        .map(this::mapToOrderItemResponse)
                        .toList())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private OrderItemResponse mapToOrderItemResponse(OrderItem orderItem) {

        return OrderItemResponse.builder()
                .productId(orderItem.getProductId())
                .productName(orderItem.getProductName())
                .quantity(orderItem.getQuantity())
                .price(orderItem.getPrice())
                .subtotal(orderItem.getSubtotal())
                .build();
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found ith order id : " + orderId));

        return mapToResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUser(Long userId) {

        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders(Long userId, String role) {

        List<Order> orders;

        if ("ROLE_ADMIN".equals(role)) {
            orders = orderRepository.findAll();
        } else {
            orders = orderRepository.findByUserId(userId);
        }

        return orders.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new OrderNotFoundException(
                                "Order not found with id : " + orderId));

        if (order.getOrderStatus() == OrderStatusEnum.DELIVERED) {
            throw new IllegalStateException(
                    "Delivered order cannot be cancelled");
        }

        if (order.getOrderStatus() == OrderStatusEnum.CANCELLED) {
            throw new IllegalStateException(
                    "Order is already cancelled");
        }

        for(OrderItem item : order.getOrderItems()){
            InventoryRequest request =
                    InventoryRequest.builder()
                            .quantity(item.getQuantity())
                            .build();

            productServiceClient.restoreInventory(
                    item.getProductId(),
                    request);
        }

        order.setOrderStatus(OrderStatusEnum.CANCELLED);

        Order updatedOrder = orderRepository.save(order);

        UserResponse user = authServiceClient.getUserById(order.getUserId());

        NotificationRequest notificationRequest = NotificationRequest.builder()
                .recipient(user.getEmail())
                .subject("Your Order Has Been Cancelled")
                .notificationType(NotificationTypeEnum.ORDER_CANCELLED)
                .referenceId(order.getId())
                .customerName(user.getFirstname() + " " + user.getLastname())
                .orderNumber(order.getOrderNumber())
                .amount(order.getTotalAmount())
                .build();

        try {
            notificationServiceClient.sendNotification(notificationRequest);
        } catch (Exception ex) {
            log.error("Failed to send order cancellation notification", ex);
        }

        return mapToResponse(updatedOrder);
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId,
                                           OrderStatusEnum orderStatus) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new OrderNotFoundException(
                                "Order not found with id : " + orderId));

        try {

            order.setOrderStatus(orderStatus);

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Invalid order status : " + orderStatus);

        }

        Order updatedOrder = orderRepository.save(order);

        return mapToResponse(updatedOrder);
    }


    @Override
    @Transactional
    public OrderResponse updatePaymentStatus(Long orderId,
                                             PaymentStatusEnum paymentStatus) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new OrderNotFoundException(
                                "Order not found with id : " + orderId));
        try {
            order.setPaymentStatus(paymentStatus);
        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Invalid payment status : "
                            + paymentStatus);

        }

        Order updatedOrder = orderRepository.save(order);

        return mapToResponse(updatedOrder);
    }

    @Override
    @Transactional
    public OrderResponse cancelAfterRefund(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new OrderNotFoundException(
                                "Order not found"));

        // Already refunded
        if (order.getPaymentStatus() == PaymentStatusEnum.REFUNDED) {
            throw new IllegalArgumentException(
                    "Order already refunded");
        }

        // Update statuses
        order.setPaymentStatus(PaymentStatusEnum.REFUNDED);
        order.setOrderStatus(OrderStatusEnum.CANCELLED);

        // Restore inventory
        for (OrderItem item : order.getOrderItems()) {

            InventoryRequest request =
                    InventoryRequest.builder()
                            .quantity(item.getQuantity())
                            .build();

            productServiceClient.restoreInventory(
                    item.getProductId(),
                    request);
        }

        Order updatedOrder = orderRepository.save(order);

        return mapToResponse(updatedOrder);
    }

    @Override
    public PaymentResponse initiatePayment(Long orderId, String paymentMethod) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new OrderNotFoundException(
                                "Order not found with id : " + orderId));
        if(order.getPaymentStatus() != PaymentStatusEnum.PENDING){
            throw new IllegalStateException(
                    "Payment cannot be initiated. Current payment status: "
                            + order.getPaymentStatus()
            );
        }

        PaymentMethodEnum paymentMethodEnum = PaymentMethodEnum.valueOf(
                paymentMethod.toUpperCase()
        );

        PaymentRequest paymentRequest = PaymentRequest.builder()
                .orderId(order.getId())
                .amount(order.getTotalAmount())
                .paymentMethod(paymentMethodEnum)
                .build();
        return paymentServiceClient.makePayment(paymentRequest);
    }
}
