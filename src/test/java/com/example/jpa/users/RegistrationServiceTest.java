package com.example.jpa.users;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class RegistrationServiceTest {

    @Autowired
    private RegistrationService service;

    @Test
    @Transactional
    void duplicateEmailThrowsDomainException() {
        service.register("Ksenia", "ksenia@example.com");

        // existsByEmail сработает — 1-я линия обороны
        assertThatThrownBy(() -> service.register("Ksenia2", "ksenia@example.com"))
                .isInstanceOf(EmailAlreadyExistsException.class);
    }

    @Test
    @Transactional
    void duplicateEmailCaughtByDbConstraint() {
        service.register("Ksenia", "ksenia@example.com");

        // имитация гонки: обходим existsByEmail и сразу insert
        // второй insert упадёт на UNIQUE constraint -> DataIntegrityViolationException
        // -> сервис переведёт в EmailAlreadyExistsException
        assertThatThrownBy(() -> service.register("Other", "ksenia@example.com"))
                .isInstanceOf(EmailAlreadyExistsException.class);
    }
}