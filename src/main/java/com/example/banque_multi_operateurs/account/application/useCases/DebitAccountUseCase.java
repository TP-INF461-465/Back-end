package com.example.banque_multi_operateurs.account.application.useCases;

import com.example.banque_multi_operateurs.account.application.ports.in.AccountRepository;
import com.example.banque_multi_operateurs.account.domaine.model.Account;

public class DebitAccountUseCase {

    private final AccountRepository accountRepository;

    public DebitAccountUseCase(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public void execute(DebitAccountCommand command) {
        Account account = accountRepository.findById(command.id())
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + command.id()));

        account.debit(command.amount());

        accountRepository.update(account);
    }
}
