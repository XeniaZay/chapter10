package com.example.jpa.tickets;

import com.example.jpa.tickets.dto.CreateTicketRequest;
import com.example.jpa.tickets.dto.TicketResponse;
import com.example.jpa.tickets.dto.TicketView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService service;

    public TicketController(TicketService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TicketResponse> create(@RequestBody CreateTicketRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    // GET /api/tickets?status=OPEN
    @GetMapping
    public List<TicketResponse> byStatus(@RequestParam String status) {
        return service.byStatus(status);
    }

    // GET /api/tickets/search?part=принтер
    @GetMapping("/search")
    public List<TicketResponse> search(@RequestParam String part) {
        return service.searchByTitle(part);
    }

    // GET /api/tickets/views?assignee=ksenia  (DTO-проекция)
    @GetMapping("/views")
    public List<TicketView> views(@RequestParam String assignee) {
        return service.viewsByAssignee(assignee);
    }

    // GET /api/tickets/page?status=OPEN&page=0&size=2
    @GetMapping("/page")
    public Page<TicketResponse> page(@RequestParam String status,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "2") int size) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt", "id"); // стабильная сортировка
        return service.page(status, PageRequest.of(page, size, sort));
    }
}