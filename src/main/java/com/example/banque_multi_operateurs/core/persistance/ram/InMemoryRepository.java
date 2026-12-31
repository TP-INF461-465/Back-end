package com.example.banque_multi_operateurs.core.persistance.ram;

import com.example.banque_multi_operateurs.core.application.ports.in.GenericRepository;
import com.example.banque_multi_operateurs.core.application.ports.in.PageResult;
import com.example.banque_multi_operateurs.core.domaine.model.BaseEntity;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRepository<T extends BaseEntity> implements GenericRepository<T> {
    protected Map<String, T> entities = new HashMap<>();

    @Override
    public T save(T entity) {
        this.entities.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public T update(T entity) {
        if (!this.entities.containsKey(entity.getId())) {
            throw new IllegalArgumentException("Entity not found: " + entity.getId());
        }
        this.entities.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public void deleteById(String id) {
        if (!this.entities.containsKey(id)) {
            throw new IllegalArgumentException("Entity not found: " + id);
        }
        this.entities.remove(id);
    }

    @Override
    public Optional<T> findById(String id) {
        var user = this.entities.get(id);
        return user == null ? Optional.empty() : Optional.of(user);
    }

    @Override
    public PageResult<T> findAll(int page, int size) {
        List<T> items = this.entities.values().stream()
                .sorted(Comparator.comparing(BaseEntity::getId))
                .skip((long) page * size)
                .limit(size)
                .toList();

        return new PageResult<>(items, page, size, this.entities.size());
    }
}
