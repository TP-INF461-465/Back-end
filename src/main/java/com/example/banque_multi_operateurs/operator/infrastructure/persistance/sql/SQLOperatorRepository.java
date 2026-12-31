package com.example.banque_multi_operateurs.operator.infrastructure.persistance.sql;

import com.example.banque_multi_operateurs.core.persistance.sql.SQLRepository;
import com.example.banque_multi_operateurs.operator.application.ports.in.OperatorRepository;
import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Declared as a bean in OperatorConfiguration. */
@Transactional
public class SQLOperatorRepository extends SQLRepository<Operator, OperatorEntity> implements OperatorRepository {

    public SQLOperatorRepository(EntityManager entityManager) {
        super(entityManager, OperatorEntity.class, OperatorEntity::fromDomain, OperatorEntity::toDomain);
    }

    @Override
    public Optional<Operator> findByCode(String code) {
        return this.entityManager
                .createQuery("SELECT o FROM OperatorEntity o WHERE o.code = :code", OperatorEntity.class)
                .setParameter("code", code)
                .getResultStream()
                .findFirst()
                .map(this.toDomain);
    }
}
