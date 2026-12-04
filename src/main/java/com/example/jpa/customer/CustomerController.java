package com.example.jpa.customer;

import com.example.jpa.customer.dto.CreateCustomerRequest;
import com.example.jpa.customer.dto.CustomerResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
class CustomerController {
    private final CustomerService service;

    CustomerController(CustomerService service) {
        this.service = service;
    }

    @PostMapping
    CustomerResponse create(@RequestBody @Valid CreateCustomerRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    CustomerResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/by-email")
    CustomerResponse getByEmail(@RequestParam String email) {
        return service.getByEmail(email);
    }
}