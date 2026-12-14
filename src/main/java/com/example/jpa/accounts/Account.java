package com.example.jpa.accounts;

import jakarta.persistence.*;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String number;

    @Column(nullable = false)
    private long balanceCents;

    protected Account() {}

    public Account(String number, long balanceCents) {
        this.number = number;
        this.balanceCents = balanceCents;
    }

    public void deposit(long amountCents) {
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.balanceCents += amountCents;
    }

    public void withdraw(long amountCents) {
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (balanceCents < amountCents) {
            throw new IllegalStateException("Insufficient funds");
        }
        this.balanceCents -= amountCents;
    }

    public Long getId() { return id; }
    public String getNumber() { return number; }
    public long getBalanceCents() { return balanceCents; }
}