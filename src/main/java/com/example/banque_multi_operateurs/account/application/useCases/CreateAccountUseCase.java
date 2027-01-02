package com.example.banque_multi_operateurs.account.application.useCases;

import com.example.banque_multi_operateurs.account.application.ports.in.AccountRepository;
import com.example.banque_multi_operateurs.account.domaine.model.Account;
import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.application.ports.out.AccountValidator;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;

import java.math.BigDecimal;
import java.util.UUID;

public class CreateAccountUseCase {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final OperatorRepository operatorRepository;
    private final OperatorFactoryProvider operatorFactoryProvider;

    public CreateAccountUseCase(AccountRepository accountRepository,
                                UserRepository userRepository,
                                OperatorRepository operatorRepository,
                                OperatorFactoryProvider operatorFactoryProvider) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.operatorRepository = operatorRepository;
        this.operatorFactoryProvider = operatorFactoryProvider;
    }

    /** Creates the account with an empty balance and returns its id. */
    public String execute(CreateAccountCommand command) {
        if (userRepository.findById(command.userId()).isEmpty()) {
            throw new IllegalArgumentException("User not found: " + command.userId());
        }

        Operator operator = operatorRepository.findById(command.operatorId())
                .orElseThrow(() -> new IllegalArgumentException("Operator not found: " + command.operatorId()));

        AccountValidator validator = operatorFactoryProvider.getFactory(operator).createAccountValidator();
        if (!validator.validateAccount(command.number())) {
            throw new IllegalArgumentException(
                    "Invalid account number for " + operator.getName() + ": " + command.number());
        }

        if (accountRepository.findByNumber(command.number()).isPresent()) {
            throw new IllegalArgumentException("Account number already used: " + command.number());
        }

        Account account = new Account(
                UUID.randomUUID().toString(),
                command.number(),
                command.userId(),
                command.operatorId(),
                command.currency(),
                BigDecimal.ZERO);

        return accountRepository.save(account).getId();
    }
}
