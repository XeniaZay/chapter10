package com.example.jpa.tickets;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(length = 100)
    private String assignee;   // может быть null — тикет без исполнителя

    protected Ticket() {}

    public Ticket(String title, TicketStatus status, String assignee) {
        this.title = title;
        this.status = status;
        this.assignee = assignee;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public TicketStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public String getAssignee() { return assignee; }
}