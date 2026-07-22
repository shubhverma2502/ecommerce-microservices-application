package com.ecommerce.authservice.service;

import com.ecommerce.authservice.payload.UserResponse;

public interface UserService {

    public UserResponse getUserById(Long userId);

}
