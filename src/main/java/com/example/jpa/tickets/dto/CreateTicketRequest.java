package com.example.jpa.tickets.dto;

public record CreateTicketRequest(String title, String status, String assignee) {}