package com.ecommerce.paymentservice.service;

import com.ecommerce.paymentservice.payload.PaymentRequest;
import com.ecommerce.paymentservice.payload.PaymentResponse;

import java.util.List;

public interface PaymentService {

    PaymentResponse makePayment(PaymentRequest request);

    PaymentResponse getPayment(Long paymentId);

    PaymentResponse getPaymentByOrder(Long orderId);

    List<PaymentResponse> getPaymentsByUser(Long userId);

    List<PaymentResponse> getAllPayments(Long userId, String role);

    PaymentResponse refundPayment(Long paymentId);
}
