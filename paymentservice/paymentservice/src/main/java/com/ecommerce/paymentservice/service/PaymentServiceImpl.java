package com.ecommerce.paymentservice.service;

import com.ecommerce.paymentservice.client.AuthServiceClient;
import com.ecommerce.paymentservice.client.NotificationServiceClient;
import com.ecommerce.paymentservice.client.OrderServiceClient;
import com.ecommerce.paymentservice.entity.Payment;
import com.ecommerce.paymentservice.enums.NotificationTypeEnum;
import com.ecommerce.paymentservice.enums.OrderStatusEnum;
import com.ecommerce.paymentservice.enums.PaymentStatusEnum;
import com.ecommerce.paymentservice.exception.InvalidPaymentException;
import com.ecommerce.paymentservice.exception.PaymentAlreadyProcessedException;
import com.ecommerce.paymentservice.exception.PaymentNotFoundException;
import com.ecommerce.paymentservice.payload.*;
import com.ecommerce.paymentservice.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PaymentServiceImpl implements PaymentService{

    private final PaymentRepository paymentRepository;
    private final OrderServiceClient orderServiceClient;
    private final NotificationServiceClient notificationServiceClient;
    private final AuthServiceClient authServiceClient;

    public PaymentServiceImpl(PaymentRepository paymentRepository, OrderServiceClient orderServiceClient, NotificationServiceClient notificationServiceClient, AuthServiceClient authServiceClient) {
        this.paymentRepository = paymentRepository;
        this.orderServiceClient = orderServiceClient;
        this.notificationServiceClient = notificationServiceClient;
        this.authServiceClient = authServiceClient;
    }

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private String generatePaymentReference() {
        return "PAY-" + System.currentTimeMillis();
    }

    private String generateTransactionId() {
        return "TXN-" + System.currentTimeMillis();
    }


    @Override
    @Transactional
    public PaymentResponse makePayment(PaymentRequest request) {

        // Check if payment already exists for the order
        if (paymentRepository.existsByOrderId(request.getOrderId())) {
            throw new PaymentAlreadyProcessedException(
                    "Payment already exists for order id : " + request.getOrderId());
        }

        // Get order details from Order Service
        OrderResponse order =
                orderServiceClient.getOrderById(request.getOrderId());

        // Validate amount
        if (request.getAmount().compareTo(order.getTotalAmount()) != 0) {
            throw new InvalidPaymentException("Payment amount does not match order amount");
        }

        // Validate payment status
        if (order.getPaymentStatus() != PaymentStatusEnum.SUCCESS &&
                order.getPaymentStatus() != PaymentStatusEnum.PENDING) {
            throw new InvalidPaymentException("Order cannot be paid");
        }

        // Create payment
        Payment payment = Payment.builder()
                .paymentReference(generatePaymentReference())
                .orderId(order.getId())
                .userId(order.getUserId())
                .amount(request.getAmount())
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatusEnum.SUCCESS)   // Simulating success
                .transactionId(generateTransactionId())
                .gatewayResponse("Payment Successful")
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // Update Order payment status
        orderServiceClient.updatePaymentStatus(
                order.getId(),
                PaymentStatusEnum.SUCCESS
        );

        // Confirm order
        orderServiceClient.updateOrderStatus(
                order.getId(),
                OrderStatusEnum.CONFIRMED
        );

        try {
            log.info("Fetching user details for userId: {}", order.getUserId());

            UserResponse response = authServiceClient
                    .getUserById(order.getUserId());

            log.info("User details fetched. Email: {}", response.getEmail());

            NotificationRequest notificationRequest =
                    NotificationRequest.builder()
                            .recipient(response.getEmail())
                            .subject("Your Order Has Been Confirmed")
                            .notificationType(NotificationTypeEnum.ORDER_CONFIRMED)
                            .referenceId(order.getId())
                            .customerName(
                                    response.getFirstname() + " " + response.getLastname())
                            .orderNumber(order.getOrderNumber())
                            .amount(payment.getAmount())
                            .paymentReference(payment.getPaymentReference())
                            .transactionId(payment.getTransactionId())
                            .build();

            log.info("Sending order confirmation notification for orderId: {}",
                    order.getId());

            NotificationResponse notificationResponse =
                    notificationServiceClient.sendNotification(notificationRequest);

            log.info("Notification service response: {}", notificationResponse);

        } catch (Exception ex) {
            log.error("Failed to send order confirmation notification for orderId: {}",
                    order.getId(), ex);
        }

        return mapToResponse(savedPayment);
    }

    private PaymentResponse mapToResponse(Payment payment) {

        return PaymentResponse.builder()
                .id(payment.getId())
                .paymentReference(payment.getPaymentReference())
                .orderId(payment.getOrderId())
                .userId(payment.getUserId())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .paymentStatus(payment.getPaymentStatus())
                .transactionId(payment.getTransactionId())
                .gatewayResponse(payment.getGatewayResponse())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found with id : " + paymentId));

        return mapToResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrder(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found for order : " + orderId));

        return mapToResponse(payment);
    }


    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByUser(Long userId) {

        return paymentRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments(Long userId, String role) {

        List<Payment> payments;

        if ("ROLE_ADMIN".equals(role)) {
            payments = paymentRepository.findAll();
        } else {
            payments = paymentRepository.findByUserId(userId);
        }

        return payments.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public PaymentResponse refundPayment(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new PaymentNotFoundException(
                                "Payment not found"));

        if (payment.getPaymentStatus() == PaymentStatusEnum.REFUNDED) {
            throw new PaymentAlreadyProcessedException(
                    "Payment already refunded");
        }

        payment.setPaymentStatus(PaymentStatusEnum.REFUNDED);
        payment.setGatewayResponse("Payment Refunded");

        Payment updatedPayment = paymentRepository.save(payment);

        OrderResponse order = orderServiceClient.cancelAfterRefund(payment.getOrderId());

        UserResponse user =
                authServiceClient.getUserById(order.getUserId());

        // Send notification
        try {

            notificationServiceClient.sendNotification(

                    NotificationRequest.builder()
                            .recipient(user.getEmail())
                            .subject("Your Refund Has Been Processed")
                            .notificationType(NotificationTypeEnum.PAYMENT_REFUNDED)
                            .referenceId(order.getId())
                            .customerName(user.getFirstname() + " " + user.getLastname())
                            .orderNumber(order.getOrderNumber())
                            .amount(updatedPayment.getAmount())
                            .paymentReference(updatedPayment.getPaymentReference())
                            .transactionId(updatedPayment.getTransactionId())
                            .build()

            );

        } catch (Exception ex) {

            log.error("Failed to send refund notification", ex);

        }

        return mapToResponse(updatedPayment);
    }
}
