package org.delcom.ifs25034springbootcashflow.adapter.repository;

import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class UserRepository extends InMemoryRepository<User, Integer> implements IUserRepository {

    private final AtomicInteger sequence = new AtomicInteger();

    @Override
    protected Integer getId(User entity) {
        return entity.getId();
    }

    @Override
    protected void setId(User entity, Integer id) {
        entity.setId(id);
    }

    @Override
    protected Integer nextId() {
        return sequence.incrementAndGet();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findBy(u -> u.getUsername().equalsIgnoreCase(username)).stream().findFirst();
    }
}
