package com.example.order_service.entity;

public enum OrderStatus {
    CREATED("Создан"),
    CONFIRMED("Подтвержден"),
    PROCESSING("В обработке"),
    COMPLETED("Завершен"),
    CANCELLED("Отменен");

    private final String russianName;

    OrderStatus(String russianName) {
        this.russianName = russianName;
    }

    @Override
    public String toString() {
        return russianName;
    }
}