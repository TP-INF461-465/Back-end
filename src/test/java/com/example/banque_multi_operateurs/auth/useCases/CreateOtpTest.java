package com.example.banque_multi_operateurs.auth.useCases;

import com.example.banque_multi_operateurs.auth.application.useCases.CreateOtpCommand;
import com.example.banque_multi_operateurs.auth.application.useCases.CreateOtpUseCase;
import com.example.banque_multi_operateurs.auth.domaine.model.Otp;
import com.example.banque_multi_operateurs.auth.infrastructure.persistance.ram.InMemoryOtpRepository;
import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import com.example.banque_multi_operateurs.user.infrastructure.persistance.ram.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateOtpTest {

    private static final String EMAIL = "marie@example.com";

    private InMemoryOtpRepository otpRepository;
    private CreateOtpUseCase useCase;

    @BeforeEach
    void setUp() {
        var userRepository = new InMemoryUserRepository();
        userRepository.save(new User("1", "Marie", "Dupont", new Email(EMAIL), "+237600000000",
                "hash", Role.CLIENT));

        otpRepository = new InMemoryOtpRepository();
        useCase = new CreateOtpUseCase(userRepository, otpRepository);
    }

    @Test
    void shouldCreateOtp() {
        String code = useCase.execute(new CreateOtpCommand(EMAIL));

        Otp otp = otpRepository.findLatestByUserId("1").orElseThrow();
        assertTrue(code.matches("[0-9]{6}"));
        assertEquals(code, otp.getCode());
        assertFalse(otp.isExpired());
    }

    @Test
    void shouldRejectUnknownEmail() {
        var command = new CreateOtpCommand("unknown@example.com");

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(command));
    }
}
