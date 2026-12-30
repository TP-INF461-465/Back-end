package com.example.banque_multi_operateurs.auth.application.useCases;

import com.example.banque_multi_operateurs.auth.application.ports.in.OtpRepository;
import com.example.banque_multi_operateurs.auth.application.ports.out.JWTService;
import com.example.banque_multi_operateurs.auth.domaine.model.Otp;
import com.example.banque_multi_operateurs.user.application.ports.in.UserRepository;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;

public class LoginWithOtpUseCase {

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final JWTService jwtService;

    public LoginWithOtpUseCase(UserRepository userRepository, OtpRepository otpRepository, JWTService jwtService) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.jwtService = jwtService;
    }

    public String execute(LoginWithOtpCommand command) {
        User user = userRepository.findByEmail(new Email(command.email()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or code"));

        Otp otp = otpRepository.findLatestByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or code"));

        if (otp.isExpired() || !otp.getCode().equals(command.code())) {
            throw new IllegalArgumentException("Invalid email or code");
        }

        // A code can only be used once
        otpRepository.deleteById(otp.getId());

        return jwtService.tokenize(user);
    }
}
