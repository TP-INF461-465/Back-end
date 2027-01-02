package com.example.banque_multi_operateurs.transaction.infrastructure.spring;

import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdUseCase;
import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.application.ports.out.TransactionProcessor;
import com.example.banque_multi_operateurs.transaction.application.useCases.CreateTransactionUseCase;
import com.example.banque_multi_operateurs.transaction.application.useCases.GetAccountTransactionsUseCase;
import com.example.banque_multi_operateurs.transaction.application.useCases.GetTransactionByIdUseCase;
import com.example.banque_multi_operateurs.transaction.application.useCases.ProcessTransactionUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransactionUseCaseConfiguration {

    @Bean
    CreateTransactionUseCase createTransactionUseCase(TransactionRepository transactionRepository,
                                                      GetAccountByIdUseCase getAccountByIdUseCase,
                                                      GetOperatorByIdUseCase getOperatorByIdUseCase,
                                                      OperatorFactoryProvider operatorFactoryProvider) {
        return new CreateTransactionUseCase(
                transactionRepository, getAccountByIdUseCase, getOperatorByIdUseCase, operatorFactoryProvider);
    }

    @Bean
    ProcessTransactionUseCase processTransactionUseCase(TransactionRepository transactionRepository,
                                                        GetAccountByIdUseCase getAccountByIdUseCase,
                                                        TransactionProcessor intraProcessor,
                                                        TransactionProcessor interProcessor) {
        return new ProcessTransactionUseCase(
                transactionRepository, getAccountByIdUseCase, intraProcessor, interProcessor);
    }

    @Bean
    GetTransactionByIdUseCase getTransactionByIdUseCase(TransactionRepository transactionRepository) {
        return new GetTransactionByIdUseCase(transactionRepository);
    }

    @Bean
    GetAccountTransactionsUseCase getAccountTransactionsUseCase(TransactionRepository transactionRepository) {
        return new GetAccountTransactionsUseCase(transactionRepository);
    }
}
