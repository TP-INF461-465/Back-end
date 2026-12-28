package com.example.banque_multi_operateurs.core.application.ports.in;

import com.example.banque_multi_operateurs.core.domaine.model.BaseEntity;

import java.util.Optional;


public interface GenericRepository<T extends BaseEntity> {

    T save(T entity);

    T update(T entity);

    void deleteById(String id);

    Optional<T> findById(String id);
}
