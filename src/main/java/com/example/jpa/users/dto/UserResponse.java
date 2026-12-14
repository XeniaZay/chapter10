package com.example.jpa.users.dto;

import com.example.jpa.customer.Customer;
import com.example.jpa.customer.dto.CustomerResponse;
import com.example.jpa.users.User;

import java.time.Instant;

public record UserResponse(Long id,
                           String name,
                           String email) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName()
        );
    }
}
