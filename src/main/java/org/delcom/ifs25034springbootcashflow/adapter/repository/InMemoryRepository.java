package org.delcom.ifs25034springbootcashflow.adapter.repository;

import org.delcom.ifs25034springbootcashflow.domain.repository.IRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Basis generik repository in-memory (dipakai unit test; data hilang saat aplikasi berhenti). */
public abstract class InMemoryRepository<T, ID> implements IRepository<T, ID> {

    private final Map<ID, T> store = new LinkedHashMap<>();

    protected abstract ID getId(T entity);

    protected abstract void setId(T entity, ID id);

    protected abstract ID nextId();

    @Override
    public T save(T entity) {
        if (getId(entity) == null) {
            setId(entity, nextId());
        }
        store.put(getId(entity), entity);
        return entity;
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public boolean deleteById(ID id) {
        return store.remove(id) != null;
    }
}
