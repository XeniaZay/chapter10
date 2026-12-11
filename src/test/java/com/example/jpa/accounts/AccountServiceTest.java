package com.example.jpa.accounts;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AccountServiceTest {

    @Autowired
    private AccountService service;
    @Autowired
    private AccountRepository repository;

    @Test
    @Transactional // тест в транзакции -> откат изменений после теста
    void depositChangesBalanceWithoutSave() {
        Account account = service.create("ACC-001", 1000);

        service.deposit(account.getId(), 500);

        Account reloaded = repository.findById(account.getId()).orElseThrow();
        assertThat(reloaded.getBalanceCents()).isEqualTo(1500); // save() не вызывали, а баланс в БД новый
    }

    @Test
    void detachedChangeIsLost() {
        Account account = service.create("ACC-002", 1000);

        service.depositOutsideTransaction(account.getId(), 500);

        Account reloaded = repository.findById(account.getId()).orElseThrow();
        assertThat(reloaded.getBalanceCents()).isEqualTo(1000); // изменение НЕ сохранилось
    }
}