package com.example.jpa.shop;

import com.example.jpa.shop.dto.OrderDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BadOrderService {

    private final OrderRepository repository;

    public BadOrderService(OrderRepository repository) {
        this.repository = repository;
    }

    // ❌ ПЛОХО: возвращаем entity наружу
    @Transactional(readOnly = true)
    public Order getOrderEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        // здесь транзакция ЗАКРЫВАЕТСЯ, order становится detached,
        // lines — ленивый незагруженный прокси
    }

}