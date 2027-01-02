package com.example.banque_multi_operateurs.account.infrastructure.spring;

import com.example.banque_multi_operateurs.account.application.ports.in.AccountRepository;
import com.example.banque_multi_operateurs.account.application.useCases.CreateAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.CreditAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.DebitAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.DeleteAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.GetUserAccountsUseCase;
import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactoryProvider;
import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AccountUseCaseConfiguration {

    @Bean
    CreateAccountUseCase createAccountUseCase(AccountRepository accountRepository,
                                              UserRepository userRepository,
                                              OperatorRepository operatorRepository,
                                              OperatorFactoryProvider operatorFactoryProvider) {
        return new CreateAccountUseCase(
                accountRepository, userRepository, operatorRepository, operatorFactoryProvider);
    }

    @Bean
    GetAccountByIdUseCase getAccountByIdUseCase(AccountRepository accountRepository) {
        return new GetAccountByIdUseCase(accountRepository);
    }

    @Bean
    GetUserAccountsUseCase getUserAccountsUseCase(AccountRepository accountRepository) {
        return new GetUserAccountsUseCase(accountRepository);
    }

    @Bean
    DebitAccountUseCase debitAccountUseCase(AccountRepository accountRepository) {
        return new DebitAccountUseCase(accountRepository);
    }

    @Bean
    CreditAccountUseCase creditAccountUseCase(AccountRepository accountRepository) {
        return new CreditAccountUseCase(accountRepository);
    }

    @Bean
    DeleteAccountUseCase deleteAccountUseCase(AccountRepository accountRepository) {
        return new DeleteAccountUseCase(accountRepository);
    }
}
