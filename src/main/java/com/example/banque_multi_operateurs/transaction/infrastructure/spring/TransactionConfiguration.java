package com.example.banque_multi_operateurs.transaction.infrastructure.spring;

import com.example.banque_multi_operateurs.account.application.useCases.CreditAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.DebitAccountUseCase;
import com.example.banque_multi_operateurs.account.application.useCases.GetAccountByIdUseCase;
import com.example.banque_multi_operateurs.operator.application.ports.out.OperatorFactoryProvider;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdUseCase;
import com.example.banque_multi_operateurs.transaction.application.ports.in.TransactionRepository;
import com.example.banque_multi_operateurs.transaction.application.ports.out.TransactionProcessor;
import com.example.banque_multi_operateurs.transaction.infrastructure.persistance.sql.SQLTransactionRepository;
import com.example.banque_multi_operateurs.transaction.infrastructure.service.InterTransactionBuilder;
import com.example.banque_multi_operateurs.transaction.infrastructure.service.IntraTransactionBuilder;
import com.example.banque_multi_operateurs.transaction.infrastructure.service.TransactionDirector;
import com.example.banque_multi_operateurs.user.application.useCases.GetUserByIdUseCase;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransactionConfiguration {

    @Bean
    TransactionRepository transactionRepository(EntityManager entityManager) {
        return new SQLTransactionRepository(entityManager);
    }

    @Bean
    TransactionDirector transactionDirector(TransactionRepository transactionRepository,
                                            GetAccountByIdUseCase getAccountByIdUseCase,
                                            DebitAccountUseCase debitAccountUseCase,
                                            CreditAccountUseCase creditAccountUseCase,
                                            GetOperatorByIdUseCase getOperatorByIdUseCase,
                                            GetUserByIdUseCase getUserByIdUseCase,
                                            OperatorFactoryProvider operatorFactoryProvider) {
        IntraTransactionBuilder intraBuilder = new IntraTransactionBuilder(transactionRepository,
                getAccountByIdUseCase, debitAccountUseCase, creditAccountUseCase,
                getOperatorByIdUseCase, getUserByIdUseCase, operatorFactoryProvider);
        InterTransactionBuilder interBuilder = new InterTransactionBuilder(transactionRepository,
                getAccountByIdUseCase, debitAccountUseCase, creditAccountUseCase,
                getOperatorByIdUseCase, getUserByIdUseCase, operatorFactoryProvider);
        return new TransactionDirector(intraBuilder, interBuilder);
    }

    @Bean
    TransactionProcessor intraProcessor(TransactionDirector transactionDirector) {
        return transactionDirector.createIntraProcessor();
    }

    @Bean
    TransactionProcessor interProcessor(TransactionDirector transactionDirector) {
        return transactionDirector.createInterProcessor();
    }
}
