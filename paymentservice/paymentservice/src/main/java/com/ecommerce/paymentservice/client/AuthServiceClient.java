package com.ecommerce.paymentservice.client;

import com.ecommerce.paymentservice.config.FeignClientConfig;
import com.ecommerce.paymentservice.payload.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "auth-service",
        url = "${auth.service.url}",
        configuration = FeignClientConfig.class
)
public interface AuthServiceClient {

    @GetMapping("/api/users/{userId}")
    UserResponse getUserById(@PathVariable Long userId);
}
