package com.example.banque_multi_operateurs.auth.infrastructure.persistance.ram;

import com.example.banque_multi_operateurs.auth.application.ports.in.OtpRepository;
import com.example.banque_multi_operateurs.auth.domaine.model.Otp;
import com.example.banque_multi_operateurs.core.persistance.ram.InMemoryRepository;

import java.util.Comparator;
import java.util.Optional;

public class InMemoryOtpRepository extends InMemoryRepository<Otp> implements OtpRepository {

    @Override
    public Optional<Otp> findLatestByUserId(String userId) {
        return this.entities.values().stream()
                .filter(otp -> otp.getUserId().equals(userId))
                .max(Comparator.comparing(Otp::getExpiresAt));
    }
}
