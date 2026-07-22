package com.ecommerce.paymentservice.client;

import com.ecommerce.paymentservice.config.FeignClientConfig;
import com.ecommerce.paymentservice.payload.NotificationRequest;
import com.ecommerce.paymentservice.payload.NotificationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "notification-service",
        url = "${notification.service.url}",
        configuration = FeignClientConfig.class
)
public interface NotificationServiceClient {

    @PostMapping("/api/notifications/send")
    NotificationResponse sendNotification(
            @RequestBody NotificationRequest request);
}
