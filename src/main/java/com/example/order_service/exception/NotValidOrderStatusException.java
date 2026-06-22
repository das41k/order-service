package com.example.order_service.exception;

public class NotValidOrderStatusException extends RuntimeException {
    public NotValidOrderStatusException(String message) {
        super(message);
    }
}
