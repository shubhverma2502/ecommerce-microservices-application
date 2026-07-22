package com.ecommerce.authservice.payload;

import lombok.Data;

@Data
public class LoginRequestPayload {
    private String email;
    private String password;
}
