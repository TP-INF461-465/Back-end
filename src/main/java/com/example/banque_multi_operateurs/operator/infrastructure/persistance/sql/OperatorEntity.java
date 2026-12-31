package com.example.banque_multi_operateurs.operator.infrastructure.persistance.sql;

import com.example.banque_multi_operateurs.operator.domaine.model.Operator;
import com.example.banque_multi_operateurs.operator.domaine.model.OperatorType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "operators")
public class OperatorEntity {

    @Id
    private String id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OperatorType type;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    /** Required by JPA. */
    protected OperatorEntity() {
    }

    public static OperatorEntity fromDomain(Operator operator) {
        OperatorEntity entity = new OperatorEntity();
        entity.id = operator.getId();
        entity.code = operator.getCode();
        entity.name = operator.getName();
        entity.type = operator.getType();
        entity.createdBy = operator.getCreatedBy();
        return entity;
    }

    public Operator toDomain() {
        return new Operator(id, code, name, type, createdBy);
    }
}
