package com.example.jpa.accounts;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {

    private final AccountRepository repository;

    public TransferService(AccountRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, long amountCents) {
        // 1. Валидация входных данных
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Amount must be positive: " + amountCents);
        }

        // 2. Загружаем оба счёта — оба становятся managed в ОДНОЙ транзакции
        Account from = repository.findById(fromId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + fromId));
        Account to = repository.findById(toId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + toId));

        // 3. Бизнес-правило: недостаточно средств -> unchecked exception
        if (from.getBalanceCents() < amountCents) {
            throw new IllegalStateException(
                    "Insufficient funds on account " + fromId +
                            ": balance=" + from.getBalanceCents() + ", requested=" + amountCents);
        }

        // 4. Списание и зачисление — dirty checking сохранит оба изменения на commit
        from.withdraw(amountCents);
        to.deposit(amountCents);
        // никакого save() — оба счёта managed, Hibernate сделает два UPDATE на commit
    }
}