package com.example.jpa.users;

import com.example.jpa.customer.Customer;
import com.example.jpa.customer.dto.CreateCustomerRequest;
import com.example.jpa.customer.dto.CustomerResponse;
import com.example.jpa.users.dto.RegisterRequest;
import com.example.jpa.users.dto.UserResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final UserRepository repository;

    public RegistrationService(UserRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public User register(String name, String email) {
        // 1-я линия обороны: быстрая проверка (UX — понятная ошибка без 500)
        if (repository.existsByEmail(email)) {
            throw new EmailAlreadyExistsException(email);
        }

        try {
            return repository.save(new User(name, email));
        } catch (DataIntegrityViolationException e) {
            // 2-я линия обороны: constraint БД. Сюда попадаем при гонке:
            // два запроса прошли existsByEmail одновременно, оба увидели "нет",
            // оба сделали insert — второй упал на UNIQUE constraint
            throw new EmailAlreadyExistsException(email);
        }
    }

    @Transactional
    public UserResponse create(RegisterRequest request) {
        User registered = register(request.name(), request.email());
        return UserResponse.from(registered);
    }
}