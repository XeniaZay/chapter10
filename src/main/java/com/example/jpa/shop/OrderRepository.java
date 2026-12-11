package com.example.jpa.shop;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // JOIN FETCH, чтобы в тесте/сервисе строки были загружены одним запросом
    @Query("select o from Order o left join fetch o.lines where o.id = :id")
    Optional<Order> findWithLines(@Param("id") Long id);

    boolean existsById(Long id);
}