package com.example.jpa.shop.dto;

public record CreateOrderLineRequest(String productName, int quantity) {}