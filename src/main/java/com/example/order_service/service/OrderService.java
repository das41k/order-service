package com.example.order_service.service;

import com.example.order_service.dto.OrderDTO;
import com.example.order_service.entity.Order;
import com.example.order_service.entity.OrderStatus;
import com.example.order_service.exception.NotValidOrderStatusException;
import com.example.order_service.exception.OrderNotFoundException;
import com.example.order_service.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;

    @Transactional
    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found"));
        return mappingToOrderRequestDTO(order);
    }

    @Transactional
    public Order createOrder(OrderDTO orderDTO) {
         try {
             OrderStatus status = OrderStatus.valueOf(orderDTO.getStatus());
             Order order = mappingToOrder(orderDTO);
             orderRepository.save(order);
             return order;
         } catch (IllegalArgumentException e) {
             throw new NotValidOrderStatusException("Order status not valid");
         }
    }



    private OrderDTO mappingToOrderRequestDTO(Order order) {
        return OrderDTO.builder()
                .customerId(order.getCustomerId())
                .status(order.getStatus().name())
                .createdAt(order.getCreatedAt())
                .build();
    }

    private Order mappingToOrder(OrderDTO orderDTO) {
        Order order = new Order();
        order.setCustomerId(orderDTO.getCustomerId());
        order.setStatus(OrderStatus.valueOf(orderDTO.getStatus()));
        order.setCreatedAt(orderDTO.getCreatedAt());
        return order;
    }
}
