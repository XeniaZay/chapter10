package com.example.jpa.shop;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OrderServiceTest {

    @Autowired
    private GoodOrderService service;
    @Autowired
    private OrderRepository repository;

    @Test
    @Transactional
    void linesAreSavedTogetherWithOrder() {
        Order order = service.create("Ksenia", new String[][]{
                {"Ноутбук", "1"}, {"Мышь", "2"}
        });

        Order reloaded = repository.findWithLines(order.getId()).orElseThrow();
        assertThat(reloaded.getLines()).hasSize(2); // строки сохранились каскадом, save() для них не звали
        assertThat(reloaded.getLines())
                .extracting(OrderLine::getProductName)
                .containsExactlyInAnyOrder("Ноутбук", "Мышь");
    }

    @Test
    @Transactional
    void removingLineFromCollectionDeletesItFromDb() {
        Order order = service.create("Ksenia", new String[][]{
                {"Ноутбук", "1"}, {"Мышь", "2"}
        });

        Long lineId = repository.findWithLines(order.getId()).orElseThrow()
                .getLines().stream()
                .filter(l -> l.getProductName().equals("Мышь"))
                .findFirst().orElseThrow().getId();

        service.removeLine(order.getId(), lineId);

        Order reloaded = repository.findWithLines(order.getId()).orElseThrow();
        assertThat(reloaded.getLines()).hasSize(1); // в коллекции одна строка
        assertThat(reloaded.getLines())
                .extracting(OrderLine::getProductName)
                .containsExactly("Ноутбук"); // "Мышь" удалена из БД orphanRemoval'ом
    }
}