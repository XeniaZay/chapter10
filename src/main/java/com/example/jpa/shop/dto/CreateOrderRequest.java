package com.example.jpa.shop.dto;

import java.util.List;

public record CreateOrderRequest(String customerName, List<CreateOrderLineRequest> lines) {}