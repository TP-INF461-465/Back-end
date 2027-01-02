package com.example.banque_multi_operateurs.transaction.infrastructure.persistance.ram;

import com.example.banque_multi_operateurs.core.persistance.ram.InMemoryRepository;
import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.domaine.model.Transaction;
import com.example.banque_multi_operateurs.transaction.domaine.model.TransactionStatus;

import java.util.Comparator;
import java.util.List;

public class InMemoryTransactionRepository extends InMemoryRepository<Transaction> implements TransactionRepository {

    @Override
    public List<Transaction> findByAccountId(String accountId) {
        return this.entities.values().stream()
                .filter(transaction -> accountId.equals(transaction.getSourceAccountId())
                        || accountId.equals(transaction.getDestinationAccountId()))
                .sorted(Comparator.comparing(Transaction::getCreatedAt).reversed())
                .toList();
    }

    @Override
    public List<Transaction> findByStatus(TransactionStatus status) {
        return this.entities.values().stream()
                .filter(transaction -> transaction.getStatus() == status)
                .sorted(Comparator.comparing(Transaction::getCreatedAt))
                .toList();
    }
}
