package com.example.banque_multi_operateurs.transaction.infrastructure.spring;

import com.example.banque_multi_operateurs.account.application.useCases.CreditAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.DebitAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdUseCase;
import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.application.ports.out.TransactionProcessor;
import com.example.banque_multi_operateurs.transaction.infrastructure.persistance.sql.SQLTransactionRepository;
import com.example.banque_multi_operateurs.transaction.infrastructure.service.ConcreteTransactionProcessor;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransactionConfiguration {

    @Bean
    TransactionRepository transactionRepository(EntityManager entityManager) {
        return new SQLTransactionRepository(entityManager);
    }

    /** Short version: only the necessary steps. */
    @Bean
    TransactionProcessor transactionProcessor(TransactionRepository transactionRepository,
                                              GetAccountByIdUseCase getAccountByIdUseCase,
                                              DebitAccountUseCase debitAccountUseCase,
                                              CreditAccountUseCase creditAccountUseCase,
                                              GetOperatorByIdUseCase getOperatorByIdUseCase,
                                              OperatorFactoryProvider operatorFactoryProvider) {
        return new ConcreteTransactionProcessor(transactionRepository, getAccountByIdUseCase,
                debitAccountUseCase, creditAccountUseCase, getOperatorByIdUseCase, operatorFactoryProvider)
                .checkAccounts()
                .checkBalance()
                .transferMoney();
    }
}
