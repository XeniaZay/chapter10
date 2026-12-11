package com.example.jpa.accounts;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    // 1) transient -> managed: save() переводит новый объект под управление EM
    @Transactional
    public Account create(String number, long initialBalanceCents) {
        return repository.save(new Account(number, initialBalanceCents));
    }

    // 2) managed + dirty checking: БЕЗ save(), изменение улетит в БД на commit
    @Transactional
    public void deposit(Long id, long amountCents) {
        Account account = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + id));
        account.deposit(amountCents);
        // никакого save()! Hibernate при commit сравнит снапшот с текущим состоянием
        // и сам сгенерирует UPDATE
    }

    // 3) detached-сценарий: сущность загружена и изменена ВНЕ транзакции
    public void depositOutsideTransaction(Long id, long amountCents) {
        Account account = repository.findById(id).orElseThrow(); // своя мини-транзакция репозитория закрылась
        account.deposit(amountCents);                            // объект уже detached
        // изменения ТЕРЯЮТСЯ: dirty checking работает только для managed-сущностей
        // в открытом Persistence Context
    }
}