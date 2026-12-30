package com.example.banque_multi_operateurs.auth.infrastructure.persistance.sql;

import com.example.banque_multi_operateurs.auth.domaine.model.Otp;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "otps")
public class OtpEntity {

    @Id
    private String id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(nullable = false)
    private String code;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    /** Required by JPA. */
    protected OtpEntity() {
    }

    public static OtpEntity fromDomain(Otp otp) {
        OtpEntity entity = new OtpEntity();
        entity.id = otp.getId();
        entity.userId = otp.getUserId();
        entity.code = otp.getCode();
        entity.expiresAt = otp.getExpiresAt();
        return entity;
    }

    public Otp toDomain() {
        return new Otp(id, userId, code, expiresAt);
    }
}
