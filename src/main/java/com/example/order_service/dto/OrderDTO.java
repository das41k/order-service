package com.example.order_service.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class OrderDTO {
    private Long customerId;
    private String status;
    private LocalDateTime createdAt;
}
