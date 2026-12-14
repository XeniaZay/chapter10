package com.example.jpa.tickets;

import com.example.jpa.tickets.dto.CreateTicketRequest;
import com.example.jpa.tickets.dto.TicketResponse;
import com.example.jpa.tickets.dto.TicketView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TicketService {

    private final TicketRepository repo;

    public TicketService(TicketRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public TicketResponse create(CreateTicketRequest request) {
        TicketStatus status = TicketStatus.valueOf(request.status().toUpperCase());
        return TicketResponse.from(repo.save(new Ticket(request.title(), status, request.assignee())));
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> byStatus(String status) {
        return repo.findByStatus(TicketStatus.valueOf(status.toUpperCase()))
                .stream().map(TicketResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TicketResponse> searchByTitle(String part) {
        return repo.findByTitleContainingIgnoreCase(part)
                .stream().map(TicketResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TicketView> viewsByAssignee(String assignee) {
        return repo.findViewsByAssignee(assignee); // проекция — наружу как есть
    }

    @Transactional(readOnly = true)
    public Page<TicketResponse> page(String status, Pageable pageable) {
        return repo.findPageByStatus(TicketStatus.valueOf(status.toUpperCase()), pageable)
                .map(TicketResponse::from);
    }
}