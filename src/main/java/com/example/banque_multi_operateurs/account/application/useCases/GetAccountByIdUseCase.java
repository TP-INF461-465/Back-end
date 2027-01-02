package com.example.banque_multi_operateurs.account.application.useCases;

import com.example.banque_multi_operateurs.account.application.ports.in.AccountRepository;
import com.example.banque_multi_operateurs.account.domaine.model.Account;

public class GetAccountByIdUseCase {

    private final AccountRepository accountRepository;

    public GetAccountByIdUseCase(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account execute(GetAccountByIdCommand command) {
        return accountRepository.findById(command.id())
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + command.id()));
    }
}
