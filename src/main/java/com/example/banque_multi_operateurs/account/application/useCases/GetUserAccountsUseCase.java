package com.example.banque_multi_operateurs.account.application.useCases;

import com.example.banque_multi_operateurs.account.application.ports.in.AccountRepository;
import com.example.banque_multi_operateurs.account.domaine.model.Account;

import java.util.List;

public class GetUserAccountsUseCase {

    private final AccountRepository accountRepository;

    public GetUserAccountsUseCase(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<Account> execute(GetUserAccountsCommand command) {
        return accountRepository.findByUserId(command.userId());
    }
}
