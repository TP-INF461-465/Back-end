package com.example.banque_multi_operateurs.user.domaine.model;

import com.example.banque_multi_operateurs.core.domaine.model.BaseEntity;
import com.example.banque_multi_operateurs.user.domaine.valueObject.Email;

public class User extends BaseEntity {

    private final Role role;
    private String firstName;
    private String lastName;
    private Email email;
    private String phoneNumber;
    /** Always the hashed password, never the raw one. */
    private String password;

    public User(String id, String firstName, String lastName, Email email,
                String phoneNumber, String password, Role role) {
        super(id);
        this.role = role;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password = password;
    }

    public Role getRole() { return role; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public Email getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getPassword() { return password; }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setEmail(Email email) {
        this.email = email;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

}
