package com.example.banque_multi_operateurs.account.useCases;

import com.example.banque_multi_operateurs.account.application.useCases.DeleteAccountCommand;
import com.example.banque_multi_operateurs.account.application.useCases.DeleteAccountUseCase;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.account.infrastructure.persistance.ram.InMemoryAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeleteAccountTest {

    private InMemoryAccountRepository accountRepository;
    private DeleteAccountUseCase useCase;

    @BeforeEach
    void setUp() {
        accountRepository = new InMemoryAccountRepository();
        useCase = new DeleteAccountUseCase(accountRepository);
    }

    @Test
    void shouldDeleteEmptyAccount() {
        accountRepository.save(new Account("1", "0123456789", "user-1", "bank-a", "XAF", BigDecimal.ZERO));

        useCase.execute(new DeleteAccountCommand("1"));

        assertTrue(accountRepository.findById("1").isEmpty());
    }

    @Test
    void shouldRejectAccountWithMoney() {
        accountRepository.save(new Account("1", "0123456789", "user-1", "bank-a", "XAF", new BigDecimal("500")));
        DeleteAccountCommand command = new DeleteAccountCommand("1");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
        assertTrue(accountRepository.findById("1").isPresent());
    }
}
