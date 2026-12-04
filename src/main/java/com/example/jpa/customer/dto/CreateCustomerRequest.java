package com.example.jpa.customer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCustomerRequest(@NotBlank(message = "email is required")
                                    @Email(message = "email must be valid")
                                    @Size(max = 255)
                                    String email,

                                    @NotBlank(message = "name is required")
                                    @Size(max = 255)
                                    String name) {
}
