package com.example.jpa.customer;


import com.example.jpa.books.BookDto;
import com.example.jpa.customer.dto.CreateCustomerRequest;
import com.example.jpa.customer.dto.CustomerResponse;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.PostMapping;

public class CustomerService {
    private final CustomerRepository repo;

    public CustomerService(CustomerRepository repo){
        this.repo = repo;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {
        Customer saved = repo.save(new Customer(request.email(), request.name()));
        return CustomerResponse.from(saved);
    }
    @Transactional(readOnly = true)
    CustomerResponse get(Long id) {
        Customer customer = repo.findById(id).orElseThrow();
        return CustomerResponse.from(customer);
    }

    @Transactional(readOnly = true)
    CustomerResponse getByEmail(String email) {
        Customer customer = repo.findByEmail(email).orElseThrow();
        return CustomerResponse.from(customer);
    }
}
