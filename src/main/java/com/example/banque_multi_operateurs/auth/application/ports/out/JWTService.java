package com.example.banque_multi_operateurs.auth.application.ports.out;

import com.example.banque_multi_operateurs.auth.domaine.model.AuthUser;
import com.example.banque_multi_operateurs.user.domaine.model.User;


public interface JWTService {
    public String tokenize(User user);
    public AuthUser parse(String token);
}
