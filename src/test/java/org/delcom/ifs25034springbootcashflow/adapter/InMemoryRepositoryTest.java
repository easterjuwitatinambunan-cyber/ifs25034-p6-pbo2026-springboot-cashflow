package org.delcom.ifs25034springbootcashflow.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25034springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25034springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs25034springbootcashflow.domain.entity.Role;
import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class InMemoryRepositoryTest {

    @Test
    void userRepositoryCrud() {
        UserRepository repo = new UserRepository();
        User saved = repo.save(new User(null, "Easter", "h", "Easter", Role.USER, null));
        assertEquals(1, saved.getId());
        repo.save(saved); // simpan ulang entitas yang sudah punya ID
        assertEquals(1, repo.findAll().size());
        assertTrue(repo.findById(1).isPresent());
        assertTrue(repo.findById(2).isEmpty());
        assertEquals("Easter", repo.findByUsername("easter").orElseThrow().getUsername());
        assertTrue(repo.findByUsername("lain").isEmpty());
        assertTrue(repo.deleteById(1));
        assertFalse(repo.deleteById(1));
    }

    @Test
    void transactionRepositoryFindsByUserNewestFirst() {
        TransactionRepository repo = new TransactionRepository();
        LocalDateTime t0 = LocalDateTime.of(2026, 1, 1, 8, 0);
        repo.save(new Transaction(null, 1, "lama", 10, TransactionType.INCOME, null, t0));
        repo.save(new Transaction(null, 2, "orang lain", 10, TransactionType.INCOME, null, t0));
        repo.save(new Transaction(null, 1, "baru", 20, TransactionType.EXPENSE, null, t0.plusDays(1)));
        List<String> names = repo.findByUserId(1).stream().map(Transaction::getDescription).toList();
        assertEquals(List.of("baru", "lama"), names);
        assertEquals(3, repo.findAll().size());
        assertEquals(1, repo.findBy(t -> t.getUserId() == 2).size());
    }
}
