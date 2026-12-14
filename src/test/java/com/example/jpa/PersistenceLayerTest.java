package com.example.jpa;

import com.example.jpa.customer.Customer;
import com.example.jpa.customer.CustomerRepository;
import com.example.jpa.shop.Order;
import com.example.jpa.shop.OrderLine;
import com.example.jpa.shop.OrderRepository;
import com.example.jpa.tickets.Ticket;
import com.example.jpa.tickets.TicketRepository;
import com.example.jpa.tickets.TicketStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
class PersistenceLayerTest {

    @Autowired
    private TestEntityManager em;   // низкоуровневый доступ: flush/clear без сервиса

    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private TicketRepository ticketRepository;

    // 1. Сохранение Customer
    @Test
    void customerIsSaved() {
        Customer saved = customerRepository.save(new Customer("Ksenia", "ksenia@example.com"));

        assertThat(saved.getId()).isNotNull(); // IDENTITY сгенерирован БД

        em.flush();
        em.clear(); // сбрасываем кеш 1-го уровня: дальше читаем РЕАЛЬНОЕ состояние БД

        Customer reloaded = customerRepository.findById(saved.getId()).orElseThrow();
        assertThat(reloaded.getName()).isEqualTo("Ksenia");
        assertThat(reloaded.getEmail()).isEqualTo("ksenia@example.com");
    }

    // 2. findByEmail
    @Test
    void findByEmailWorks() {
        customerRepository.save(new Customer("Ksenia", "ksenia@example.com"));

        assertThat(customerRepository.findByEmail("ksenia@example.com")).isPresent();
        assertThat(customerRepository.findByEmail("nope@example.com")).isEmpty();
    }

    // 3. Unique constraint на email — ловим нарушение на flush
    @Test
    void duplicateEmailViolatesUniqueConstraint() {
        customerRepository.save(new Customer("A", "dup@example.com"));
        em.flush();
        em.clear();

        assertThatThrownBy(() ->
                customerRepository.saveAndFlush(new Customer("B", "dup@example.com")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    // 4. Order + OrderLine каскадом
    @Test
    void orderIsSavedWithLinesByCascade() {
        Order order = new Order("Ksenia");
        order.addLine("Ноутбук", 1);
        order.addLine("Мышь", 2);

        Order saved = orderRepository.save(order); // save() только корня!
        em.flush();
        em.clear();

        Order reloaded = orderRepository.findWithLines(saved.getId()).orElseThrow();
        assertThat(reloaded.getLines()).hasSize(2); // строки сохранились каскадом
    }

    // 5. orphanRemoval
    @Test
    void removedLineIsDeletedFromDb() {
        Order order = new Order("Ksenia");
        order.addLine("Ноутбук", 1);
        order.addLine("Мышь", 2);
        Order saved = orderRepository.save(order);
        em.flush();
        em.clear();

        Order managed = orderRepository.findWithLines(saved.getId()).orElseThrow();
        OrderLine mouse = managed.getLines().stream()
                .filter(l -> l.getProductName().equals("Мышь"))
                .findFirst().orElseThrow();
        managed.removeLine(mouse); // убрали из коллекции

        em.flush();
        em.clear();

        Order reloaded = orderRepository.findWithLines(saved.getId()).orElseThrow();
        assertThat(reloaded.getLines()).hasSize(1); // DELETE сработал
    }

    // 6. JPQL @Query + 7. пагинация
    @Test
    void jpqlQueryAndPaginationWork() {
        for (int i = 1; i <= 5; i++) {
            ticketRepository.save(new Ticket("Ticket " + i, TicketStatus.OPEN, "ksenia"));
        }
        em.flush();
        em.clear();

        Page<Ticket> page = ticketRepository.findPageByStatus(
                TicketStatus.OPEN,
                PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "createdAt", "id")));

        assertThat(page.getTotalElements()).isEqualTo(5);
        assertThat(page.getContent()).hasSize(2);
    }

    // 8. Enum хранится строкой
    @Test
    void enumIsStoredAsString() {
        Ticket saved = ticketRepository.save(new Ticket("T", TicketStatus.IN_PROGRESS, "ksenia"));
        em.flush();
        em.clear();

        // читаем "сырое" значение из БД, минуя entity-маппинг
        String raw = (String) em.getEntityManager()
                .createNativeQuery("select status from tickets where id = :id")
                .setParameter("id", saved.getId())
                .getSingleResult();

        assertThat(raw).isEqualTo("IN_PROGRESS"); // не 1 (ordinal)!
    }
}