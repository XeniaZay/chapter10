package com.example.jpa.shop;

import jakarta.persistence.*;

@Entity
@Table(name = "order_lines")
public class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String productName;

    @Column(nullable = false)
    private int quantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    protected OrderLine() {}

    OrderLine(String productName, int quantity) {
        this.productName = productName;
        this.quantity = quantity;
    }

    void setOrder(Order order) { // package-private: связь меняем только через helper'ы Order
        this.order = order;
    }

    public Long getId() { return id; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public Order getOrder() { return order; }
}