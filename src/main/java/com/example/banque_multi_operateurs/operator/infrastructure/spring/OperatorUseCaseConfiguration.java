package com.example.banque_multi_operateurs.operator.infrastructure.spring;

import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.application.useCases.CreateOperatorUseCase;
import com.example.banque_multi_operateurs.operator.application.useCases.DeleteOperatorUseCase;
import com.example.banque_multi_operateurs.operator.application.useCases.GetAllOperatorsUseCase;
import com.example.banque_multi_operateurs.operator.application.useCases.GetOperatorByIdUseCase;
import com.example.banque_multi_operateurs.operator.application.useCases.UpdateOperatorUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OperatorUseCaseConfiguration {

    @Bean
    CreateOperatorUseCase createOperatorUseCase(OperatorRepository operatorRepository) {
        return new CreateOperatorUseCase(operatorRepository);
    }

    @Bean
    UpdateOperatorUseCase updateOperatorUseCase(OperatorRepository operatorRepository) {
        return new UpdateOperatorUseCase(operatorRepository);
    }

    @Bean
    GetOperatorByIdUseCase getOperatorByIdUseCase(OperatorRepository operatorRepository) {
        return new GetOperatorByIdUseCase(operatorRepository);
    }

    @Bean
    GetAllOperatorsUseCase getAllOperatorsUseCase(OperatorRepository operatorRepository) {
        return new GetAllOperatorsUseCase(operatorRepository);
    }

    @Bean
    DeleteOperatorUseCase deleteOperatorUseCase(OperatorRepository operatorRepository) {
        return new DeleteOperatorUseCase(operatorRepository);
    }
}
