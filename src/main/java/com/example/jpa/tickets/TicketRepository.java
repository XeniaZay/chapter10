package com.example.jpa.tickets;

import com.example.jpa.tickets.dto.TicketView;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // --- Derived queries (по имени метода) ---

    List<Ticket> findByStatus(TicketStatus status);

    List<Ticket> findByTitleContainingIgnoreCase(String part);

    boolean existsByTitleIgnoreCase(String title);

    // --- @Query (JPQL) ---

    @Query("""
            select t from Ticket t
            where t.status = :status
              and t.createdAt between :from and :to
            """)
    List<Ticket> findByStatusAndPeriod(@Param("status") TicketStatus status,
                                       @Param("from") Instant from,
                                       @Param("to") Instant to);

    // --- DTO-проекция ---

    @Query("""
            select t.id as id, t.title as title, t.status as status, t.createdAt as createdAt
            from Ticket t
            where t.assignee = :assignee
            """)
    List<TicketView> findViewsByAssignee(@Param("assignee") String assignee);

    // --- Пагинация ---

    // Стабильная сортировка: createdAt + id (тай-брейкер!)
    @Query("""
            select t from Ticket t
            where t.status = :status
            """)
    Page<Ticket> findPageByStatus(@Param("status") TicketStatus status, Pageable pageable);
}