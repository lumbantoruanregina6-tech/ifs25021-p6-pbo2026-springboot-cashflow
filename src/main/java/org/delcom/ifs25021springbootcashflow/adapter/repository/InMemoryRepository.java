package org.delcom.ifs25021springbootcashflow.adapter.repository;

import org.delcom.ifs25021springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/** Implementasi generik in-memory (untuk unit test). */
public abstract class InMemoryRepository<T> implements IRepository<T, Integer> {
    private final Map<Integer, T> store = new LinkedHashMap<>();
    private final String entityName;
    private int nextId = 1;

    protected InMemoryRepository(String entityName) {
        this.entityName = entityName;
    }

    protected abstract int idOf(T entity);

    protected abstract void assignId(T entity, int id);

    @Override
    public synchronized T save(T entity) {
        if (idOf(entity) <= 0) assignId(entity, nextId);
        nextId = Math.max(nextId, idOf(entity) + 1);
        store.put(idOf(entity), entity);
        return entity;
    }

    @Override
    public synchronized Optional<T> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public synchronized List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public synchronized List<T> findBy(Predicate<T> predicate) {
        return store.values().stream().filter(predicate).toList();
    }

    @Override
    public synchronized void deleteById(Integer id) throws EntityNotFoundException {
        if (store.remove(id) == null) throw new EntityNotFoundException(entityName, id);
    }
}
