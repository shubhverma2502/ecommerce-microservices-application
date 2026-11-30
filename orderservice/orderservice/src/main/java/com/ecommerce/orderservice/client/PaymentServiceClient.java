package com.ecommerce.orderservice.client;


import com.ecommerce.orderservice.config.FeignClientConfig;
import com.ecommerce.orderservice.payload.PaymentRequest;
import com.ecommerce.orderservice.payload.PaymentResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "payment-service",
        url = "${payment.service.url}",
        configuration = FeignClientConfig.class
)
public interface PaymentServiceClient {

    @PostMapping("/api/payments/make-payment")
    PaymentResponse makePayment(
            @RequestBody PaymentRequest paymentRequest
    );
}
