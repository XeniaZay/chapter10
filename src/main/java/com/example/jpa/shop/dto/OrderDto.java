package com.example.jpa.shop.dto;

import com.example.jpa.shop.Order;

import java.util.List;

public record OrderDto(Long id, String customerName, List<OrderLineDto> lines) {

    public static OrderDto from(Order o) {
        return new OrderDto(o.getId(), o.getCustomerName(),
                o.getLines().stream().map(OrderLineDto::from).toList());
    }
}