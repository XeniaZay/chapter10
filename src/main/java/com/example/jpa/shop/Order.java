package com.example.jpa.shop;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String customerName;

    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLine> lines = new ArrayList<>();

    protected Order() {}

    public Order(String customerName) {
        this.customerName = customerName;
    }

    // helper: поддерживает ОБЕ стороны связи
    public void addLine(String productName, int quantity) {
        OrderLine line = new OrderLine(productName, quantity);
        lines.add(line);
        line.setOrder(this);
    }

    // helper: удаление из коллекции + orphanRemoval удалит строку из БД
    public void removeLine(OrderLine line) {
        lines.remove(line);
        line.setOrder(null);
    }

    public Long getId() { return id; }
    public String getCustomerName() { return customerName; }
    public List<OrderLine> getLines() { return List.copyOf(lines); } // защитная копия
}