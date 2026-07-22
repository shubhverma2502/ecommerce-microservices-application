package com.ecommerce.orderservice.exception;

public class InvalidPaymentStatusException extends RuntimeException{

    public InvalidPaymentStatusException(String message){
        super(message);
    }
}
