package com.example.banque_multi_operateurs.auth.infrastructure.persistance.sql;

import com.example.banque_multi_operateurs.auth.application.ports.in.OtpRepository;
import com.example.banque_multi_operateurs.auth.domaine.model.Otp;
import com.example.banque_multi_operateurs.core.persistance.sql.SQLRepository;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Transactional
public class SQLOtpRepository extends SQLRepository<Otp, OtpEntity> implements OtpRepository {

    public SQLOtpRepository(EntityManager entityManager) {
        super(entityManager, OtpEntity.class, OtpEntity::fromDomain, OtpEntity::toDomain);
    }

    @Override
    public Optional<Otp> findLatestByUserId(String userId) {
        return this.entityManager
                .createQuery("SELECT o FROM OtpEntity o WHERE o.userId = :userId ORDER BY o.expiresAt DESC", OtpEntity.class)
                .setParameter("userId", userId)
                .setMaxResults(1)
                .getResultStream()
                .findFirst()
                .map(this.toDomain);
    }
}
