package com.example.banque_multi_operateurs.auth.application.ports.in;

import com.example.banque_multi_operateurs.auth.domaine.model.Otp;
import com.example.banque_multi_operateurs.core.application.ports.in.GenericRepository;

import java.util.Optional;

public interface OtpRepository extends GenericRepository<Otp> {

    /** A user may ask for several codes: only the one that expires last counts. */
    Optional<Otp> findLatestByUserId(String userId);
}
