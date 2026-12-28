package com.example.banque_multi_operateurs.core.domaine.model;

public abstract class BaseEntity {

    private String id;

    protected BaseEntity() {
    }

    protected BaseEntity(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
