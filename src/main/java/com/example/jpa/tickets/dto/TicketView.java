package com.example.jpa.tickets.dto;

import com.example.jpa.tickets.TicketStatus;

import java.time.Instant;

public interface TicketView {
    Long getId();
    String getTitle();
    TicketStatus getStatus();
    Instant getCreatedAt();
}