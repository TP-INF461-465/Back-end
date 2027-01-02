package com.example.banque_multi_operateurs.account.infrastructure.persistance.ram;

import com.example.banque_multi_operateurs.account.application.ports.in.AccountRepository;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.core.persistance.ram.InMemoryRepository;

import java.util.List;
import java.util.Optional;

public class InMemoryAccountRepository extends InMemoryRepository<Account> implements AccountRepository {

    @Override
    public Optional<Account> findByNumber(String number) {
        return this.entities.values().stream()
                .filter(account -> account.getNumber().equals(number))
                .findFirst();
    }

    @Override
    public List<Account> findByUserId(String userId) {
        return this.entities.values().stream()
                .filter(account -> account.getUserId().equals(userId))
                .toList();
    }
}
