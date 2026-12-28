package com.example.banque_multi_operateurs.auth.application.useCases;

import com.example.banque_multi_operateurs.auth.application.ports.in.OtpRepository;
import com.example.banque_multi_operateurs.auth.domaine.model.Otp;
import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public class CreateOtpUseCase {

    private static final Duration VALIDITY = Duration.ofMinutes(5);

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final SecureRandom random = new SecureRandom();

    public CreateOtpUseCase(UserRepository userRepository, OtpRepository otpRepository) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
    }

    /** Returns the code to send to the user, never to the HTTP caller. */
    public String execute(CreateOtpCommand command) {
        User user = userRepository.findByEmail(new Email(command.email()))
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String code = String.format("%06d", random.nextInt(1_000_000));
        Instant expiresAt = Instant.now().plus(VALIDITY);

        otpRepository.save(new Otp(UUID.randomUUID().toString(), user.getId(), code, expiresAt));

        return code;
    }
}
