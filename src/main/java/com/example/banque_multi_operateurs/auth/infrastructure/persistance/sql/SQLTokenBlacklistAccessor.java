package com.example.banque_multi_operateurs.auth.infrastructure.persistance.sql;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SQLTokenBlacklistAccessor extends JpaRepository<TokenBlacklistEntity, String> {
}
