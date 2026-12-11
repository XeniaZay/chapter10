package com.example.jpa.customer;

import com.example.jpa.customer.dto.CreateCustomerRequest;
import com.example.jpa.customer.dto.CustomerResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new IllegalStateException("Email already exists: " + request.email());
        }
        Customer saved = repository.save(new Customer(request.name(), request.email()));
        return CustomerResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {
        return repository.findById(id)
                .map(CustomerResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAll() {
        return repository.findAll().stream().map(CustomerResponse::from).toList();
    }

    @Transactional
    public CustomerResponse rename(Long id, String newName) {
        Customer customer = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + id));
        customer.rename(newName); // dirty checking: save() не нужен!
        return CustomerResponse.from(customer);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Customer not found: " + id);
        }
        repository.deleteById(id);
    }
}