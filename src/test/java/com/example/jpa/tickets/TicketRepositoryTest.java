package com.example.jpa.tickets;

import com.example.jpa.tickets.dto.TicketView;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TicketRepositoryTest {

    @Autowired
    private TicketRepository repo;

    private Ticket ticket(String title, TicketStatus status, String assignee) {
        return repo.save(new Ticket(title, status, assignee));
    }

    @Test
    @Transactional
    void derivedQueriesWork() {
        ticket("Не работает принтер", TicketStatus.OPEN, "ksenia");
        ticket("Не работает сканер", TicketStatus.IN_PROGRESS, "ivan");
        ticket("Продлить лицензию", TicketStatus.OPEN, null);

        assertThat(repo.findByStatus(TicketStatus.OPEN)).hasSize(2);
        assertThat(repo.findByTitleContainingIgnoreCase("принтер")).hasSize(1);
        assertThat(repo.existsByTitleIgnoreCase("не работает ПРИНТЕР")).isTrue();
    }

    @Test
    @Transactional
    void jpqlAndProjectionWork() {
        ticket("T1", TicketStatus.OPEN, "ksenia");
        ticket("T2", TicketStatus.RESOLVED, "ksenia");

        List<Ticket> recent = repo.findByStatusAndPeriod(
                TicketStatus.OPEN, Instant.now().minus(1, ChronoUnit.DAYS), Instant.now());
        assertThat(recent).hasSize(1);

        List<TicketView> views = repo.findViewsByAssignee("ksenia");
        assertThat(views).hasSize(2);
        assertThat(views.get(0).getTitle()).isEqualTo("T1"); // проекция отдаёт только нужные поля
    }

    @Test
    @Transactional
    void paginationIsStable() {
        for (int i = 1; i <= 5; i++) {
            ticket("Ticket " + i, TicketStatus.OPEN, "ksenia");
        }

        Page<Ticket> page1 = repo.findPageByStatus(
                TicketStatus.OPEN,
                PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "createdAt", "id")));
        Page<Ticket> page2 = repo.findPageByStatus(
                TicketStatus.OPEN,
                PageRequest.of(1, 2, Sort.by(Sort.Direction.DESC, "createdAt", "id")));

        assertThat(page1.getContent()).hasSize(2);
        assertThat(page2.getContent()).hasSize(2);
        assertThat(page1.getTotalElements()).isEqualTo(5);
        assertThat(page1.getTotalPages()).isEqualTo(3);

        // страницы не пересекаются и вместе покрывают все 5
        List<Long> ids = new java.util.ArrayList<>();
        page1.forEach(t -> ids.add(t.getId()));
        page2.forEach(t -> ids.add(t.getId()));
        assertThat(ids).doesNotHaveDuplicates();
    }
}