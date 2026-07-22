package com.ecommerce.authservice.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponsePayload {

    private String token;
    private String type = "Bearer";
    private Long id;
    private String email;
    private String firstname;
    private String lastname;
    private List<String> roles;

}
