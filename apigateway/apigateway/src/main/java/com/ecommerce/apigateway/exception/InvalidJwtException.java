package com.ecommerce.apigateway.exception;

public class InvalidJwtException extends RuntimeException {

    public InvalidJwtException(String message){
        super(message);
    }
}
