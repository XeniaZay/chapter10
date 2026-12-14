package com.example.jpa.accounts;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class TransferServiceTest {

    @Autowired
    private TransferService transferService;
    @Autowired
    private AccountService accountService;
    @Autowired
    private AccountRepository repository;

    @Test
    @Transactional
    void successfulTransfer() {
        Account from = accountService.create("ACC-FROM", 1000);
        Account to = accountService.create("ACC-TO", 500);

        transferService.transfer(from.getId(), to.getId(), 300);

        assertThat(repository.findById(from.getId()).orElseThrow().getBalanceCents()).isEqualTo(700);
        assertThat(repository.findById(to.getId()).orElseThrow().getBalanceCents()).isEqualTo(800);
    }

    @Test
    @Transactional
    void rollbackOnInsufficientFunds() {
        Account from = accountService.create("ACC-FROM2", 100);
        Account to = accountService.create("ACC-TO2", 500);

        assertThatThrownBy(() -> transferService.transfer(from.getId(), to.getId(), 999))
                .isInstanceOf(IllegalStateException.class);

        // ОБА баланса не изменились — транзакция откатилась целиком
        assertThat(repository.findById(from.getId()).orElseThrow().getBalanceCents()).isEqualTo(100);
        assertThat(repository.findById(to.getId()).orElseThrow().getBalanceCents()).isEqualTo(500);
    }
}