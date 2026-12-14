package com.example.jpa.tickets.dto;

import com.example.jpa.tickets.Ticket;

import java.time.Instant;

public record TicketResponse(Long id, String title, String status,
                             Instant createdAt, String assignee) {

    public static TicketResponse from(Ticket t) {
        return new TicketResponse(t.getId(), t.getTitle(),
                t.getStatus().name(), t.getCreatedAt(), t.getAssignee());
    }
}