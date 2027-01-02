package com.example.banque_multi_operateurs.operator.application.ports.out;

import com.example.banque_multi_operateurs.operator.domaine.model.Operator;

/** The only place that chooses the factory of an operator. */
public interface OperatorFactoryProvider {

    OperatorFactory getFactory(Operator operator);
}
