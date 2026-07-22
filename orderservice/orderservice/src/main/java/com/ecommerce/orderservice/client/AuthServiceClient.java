package com.ecommerce.orderservice.client;

import com.ecommerce.orderservice.config.FeignClientConfig;
import com.ecommerce.orderservice.payload.UserResponse;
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
