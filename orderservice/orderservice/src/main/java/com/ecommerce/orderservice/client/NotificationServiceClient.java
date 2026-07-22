package com.ecommerce.orderservice.client;

import com.ecommerce.orderservice.config.FeignClientConfig;
import com.ecommerce.orderservice.payload.NotificationRequest;
import com.ecommerce.orderservice.payload.NotificationResponse;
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
