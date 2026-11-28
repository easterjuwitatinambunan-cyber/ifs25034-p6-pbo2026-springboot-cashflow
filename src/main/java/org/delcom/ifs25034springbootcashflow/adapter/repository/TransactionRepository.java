package org.delcom.ifs25034springbootcashflow.adapter.repository;

import org.delcom.ifs25034springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25034springbootcashflow.domain.repository.ITransactionRepository;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class TransactionRepository extends InMemoryRepository<Transaction, Integer>
        implements ITransactionRepository {

    private final AtomicInteger sequence = new AtomicInteger();

    @Override
    protected Integer getId(Transaction entity) {
        return entity.getId();
    }

    @Override
    protected void setId(Transaction entity, Integer id) {
        entity.setId(id);
    }

    @Override
    protected Integer nextId() {
        return sequence.incrementAndGet();
    }

    @Override
    public List<Transaction> findByUserId(int userId) {
        return findBy(t -> t.getUserId() == userId).stream()
                .sorted(SortOption.NEWEST_FIRST.comparator())
                .toList();
    }
}
