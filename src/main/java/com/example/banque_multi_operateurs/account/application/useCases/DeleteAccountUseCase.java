package com.example.banque_multi_operateurs.account.application.useCases;

import com.example.banque_multi_operateurs.account.application.ports.in.AccountRepository;
import com.example.banque_multi_operateurs.account.domaine.model.Account;

public class DeleteAccountUseCase {

    private final AccountRepository accountRepository;

    public DeleteAccountUseCase(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public void execute(DeleteAccountCommand command) {
        Account account = accountRepository.findById(command.id())
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + command.id()));

        if (account.getBalance().signum() != 0) {
            throw new IllegalArgumentException("Account must be empty before being deleted");
        }

        accountRepository.deleteById(command.id());
    }
}
