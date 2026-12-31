package com.example.banque_multi_operateurs.core.persistance.sql;

import com.example.banque_multi_operateurs.core.application.ports.in.GenericRepository;
import com.example.banque_multi_operateurs.core.application.ports.in.PageResult;
import com.example.banque_multi_operateurs.core.domaine.model.BaseEntity;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * @param <T> domain object (e.g. User)
 * @param <E> JPA entity mapped to the table (e.g. UserEntity)
 */
@Transactional
public class SQLRepository<T extends BaseEntity, E> implements GenericRepository<T> {
    protected final EntityManager entityManager;
    protected final Class<E> entityClass;
    protected final Function<T, E> toEntity;
    protected final Function<E, T> toDomain;

    public SQLRepository(EntityManager entityManager, Class<E> entityClass,
                         Function<T, E> toEntity, Function<E, T> toDomain) {
        this.entityManager = entityManager;
        this.entityClass = entityClass;
        this.toEntity = toEntity;
        this.toDomain = toDomain;
    }

    @Override
    public T save(T entity) {
        this.entityManager.persist(this.toEntity.apply(entity));
        return entity;
    }

    @Override
    public T update(T entity) {
        var existing = this.entityManager.find(this.entityClass, entity.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Entity not found: " + entity.getId());
        }
        this.entityManager.merge(this.toEntity.apply(entity));
        return entity;
    }

    @Override
    public void deleteById(String id) {
        this.entityManager.remove(this.findEntityOrThrow(id));
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(this.entityManager.find(this.entityClass, id))
                .map(this.toDomain);
    }

    @Override
    public PageResult<T> findAll(int page, int size) {
        String entityName = this.entityManager.getMetamodel().entity(this.entityClass).getName();

        // Always the same order, otherwise an element could appear on two pages
        List<T> items = this.entityManager
                .createQuery("SELECT e FROM " + entityName + " e ORDER BY e.id", this.entityClass)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultStream()
                .map(this.toDomain)
                .toList();

        long total = this.entityManager
                .createQuery("SELECT COUNT(e) FROM " + entityName + " e", Long.class)
                .getSingleResult();

        return new PageResult<>(items, page, size, total);
    }

    private E findEntityOrThrow(String id) {
        E existing = this.entityManager.find(this.entityClass, id);
        if (existing == null) {
            throw new IllegalArgumentException("Entity not found: " + id);
        }
        return existing;
    }
}

