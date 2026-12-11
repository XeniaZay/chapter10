package com.example.jpa.shop.dto;

import com.example.jpa.shop.OrderLine;

public record OrderLineDto(Long id, String productName, int quantity) {

    public static OrderLineDto from(OrderLine l) {
        return new OrderLineDto(l.getId(), l.getProductName(), l.getQuantity());
    }
}