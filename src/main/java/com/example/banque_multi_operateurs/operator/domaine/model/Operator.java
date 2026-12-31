package com.example.banque_multi_operateurs.operator.domaine.model;

import com.example.banque_multi_operateurs.core.domaine.model.BaseEntity;

public class Operator extends BaseEntity {

    private final String code;
    private final OperatorType type;
    /** Id of the user who created the operator. */
    private final String createdBy;
    private String name;

    public Operator(String id, String code, String name, OperatorType type, String createdBy) {
        super(id);
        this.code = code;
        this.name = name;
        this.type = type;
        this.createdBy = createdBy;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public OperatorType getType() { return type; }
    public String getCreatedBy() { return createdBy; }

    public void setName(String name) {
        this.name = name;
    }

}
