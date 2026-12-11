package com.example.jpa.shop;

import com.example.jpa.shop.dto.CreateOrderLineRequest;
import com.example.jpa.shop.dto.CreateOrderRequest;
import com.example.jpa.shop.dto.OrderDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GoodOrderService {

    private final OrderRepository repository;

    public GoodOrderService(OrderRepository repository) {
        this.repository = repository;
    }

    // создаём ТОЛЬКО корень: строки сохранятся каскадом
    @Transactional
    public Order create(String customerName, String[][] lines) {
        Order order = new Order(customerName);
        for (String[] line : lines) {
            order.addLine(line[0], Integer.parseInt(line[1]));
        }
        return repository.save(order);
    }

    @Transactional
    public void removeLine(Long orderId, Long lineId) {
        Order order = repository.findWithLines(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        OrderLine line = order.getLines().stream()
                .filter(l -> l.getId().equals(lineId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Line not found: " + lineId));
        order.removeLine(line);
        // никакого save(): dirty checking + orphanRemoval сделают DELETE
    }

    @Transactional
    public OrderDto createDto(CreateOrderRequest request) {
        Order order = new Order(request.customerName());
        for (CreateOrderLineRequest line : request.lines()) {
            order.addLine(line.productName(), line.quantity());
        }
        Order saved = repository.save(order); // строки сохранятся каскадом
        return OrderDto.from(saved);          // saved managed, lines доступны — ок
    }


    // ✅ ХОРОШО: DTO собирается ВНУТРИ транзакции
    @Transactional(readOnly = true)
    public OrderDto getOrder(Long id) {
        Order order = repository.findWithLines(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
        return OrderDto.from(order); // lines уже загружены JOIN FETCH'ом, сессия ещё открыта
    }
}