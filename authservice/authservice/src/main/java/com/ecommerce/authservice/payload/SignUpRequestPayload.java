package com.ecommerce.authservice.payload;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SignUpRequestPayload {

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String firstname;

    @NotBlank
    private String lastname;

    @NotBlank
    private String password;

    @NotBlank
    private String confirmPassword;

    @NotBlank
    private String mobileNumber;

    public boolean isPasswordAndConfirmPasswordMatches() {
        return password != null
                && password.equals(confirmPassword);
    }
}