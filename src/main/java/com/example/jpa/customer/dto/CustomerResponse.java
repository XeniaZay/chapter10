package com.example.jpa.customer.dto;

import com.example.jpa.customer.Customer;

public record CustomerResponse(Long id,
                               String email,
                               String name,
                               boolean active) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getEmail(),
                customer.getName(),
                customer.isActive()
        );
    }
}
