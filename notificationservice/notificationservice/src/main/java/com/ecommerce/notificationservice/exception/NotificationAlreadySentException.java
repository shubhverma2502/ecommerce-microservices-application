package com.ecommerce.notificationservice.exception;

public class NotificationAlreadySentException extends RuntimeException{

    public NotificationAlreadySentException(String message){
        super(message);
    }
}
