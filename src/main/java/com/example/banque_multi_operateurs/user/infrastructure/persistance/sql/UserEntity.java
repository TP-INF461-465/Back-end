package com.example.banque_multi_operateurs.user.infrastructure.persistance.sql;

import com.example.banque_multi_operateurs.user.domaine.model.Role;
import com.example.banque_multi_operateurs.user.domaine.model.User;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    private String id;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    /** Always the hashed password, never the raw one. */
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /** Required by JPA. */
    protected UserEntity() {
    }

    public static UserEntity fromDomain(User user) {
        UserEntity entity = new UserEntity();
        entity.id = user.getId();
        entity.firstName = user.getFirstName();
        entity.lastName = user.getLastName();
        entity.email = user.getEmail().value();
        entity.phoneNumber = user.getPhoneNumber();
        entity.password = user.getPassword();
        entity.role = user.getRole();
        return entity;
    }

    public User toDomain() {

        return new User(id, firstName, lastName, new Email(email), phoneNumber, password, role);
    }
}
