package org.delcom.ifs25034springbootcashflow.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25034springbootcashflow.adapter.repository.JdbcTransactionRepository;
import org.delcom.ifs25034springbootcashflow.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25034springbootcashflow.adapter.repository.SchemaInitializer;
import org.delcom.ifs25034springbootcashflow.domain.entity.Role;
import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** Tes JDBC memakai H2 in-memory (bukan PostgreSQL). */
class JdbcRepositoryTest {

    private JdbcUserRepository users;
    private JdbcTransactionRepository transactions;
    private int userId;

    @BeforeEach
    void setUp() {
        DataSource ds = new DriverManagerDataSource(
                "jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        SchemaInitializer.initialize(ds);
        SchemaInitializer.initialize(ds); // idempotent (IF NOT EXISTS)
        users = new JdbcUserRepository(ds);
        transactions = new JdbcTransactionRepository(ds);
        userId = users.save(new User(null, "Easter", "hash", "Easter J", Role.USER, null)).getId();
    }

    @Test
    void userCrud() {
        assertTrue(userId > 0);
        User found = users.findById(userId).orElseThrow();
        assertEquals("Easter J", found.getFullName());
        assertEquals(Role.USER, found.getRole());
        assertNull(found.getPhotoPath());

        found.setFullName("Nama Baru");
        found.setPasswordHash("hash2");
        found.setPhotoPath("foto.png");
        users.save(found);
        User updated = users.findById(userId).orElseThrow();
        assertEquals("Nama Baru", updated.getFullName());
        assertEquals("hash2", updated.getPasswordHash());
        assertEquals("foto.png", updated.getPhotoPath());

        assertEquals(userId, users.findByUsername("easter").orElseThrow().getId());
        assertTrue(users.findByUsername("tidak-ada").isEmpty());
        assertTrue(users.findById(999).isEmpty());
        assertEquals(1, users.findAll().size());
        assertTrue(users.deleteById(userId));
        assertFalse(users.deleteById(userId));
    }

    @Test
    void transactionCrudAndOrdering() {
        LocalDateTime t0 = LocalDateTime.of(2026, 2, 1, 9, 30, 15);
        Transaction first = transactions.save(
                new Transaction(null, userId, "Gaji", 5000000, TransactionType.INCOME, null, t0));
        Transaction second = transactions.save(
                new Transaction(null, userId, "Makan", 25000, TransactionType.EXPENSE, "bukti.png", t0.plusHours(2)));
        assertTrue(second.getId() > first.getId());

        Transaction found = transactions.findById(second.getId()).orElseThrow();
        assertEquals("Makan", found.getDescription());
        assertEquals(25000, found.getAmount());
        assertEquals(TransactionType.EXPENSE, found.getType());
        assertEquals("bukti.png", found.getProofPath());
        assertEquals(t0.plusHours(2), found.getCreatedAt());

        List<Integer> newestFirst = transactions.findByUserId(userId).stream().map(Transaction::getId).toList();
        assertEquals(List.of(second.getId(), first.getId()), newestFirst);
        assertEquals(2, transactions.findAll().size());
        assertEquals(1, transactions.findBy(t -> t.getAmount() > 100000).size());
        assertEquals(0, transactions.findByUserId(999).size());

        first.setProofPath("baru.jpg");
        transactions.save(first);
        assertEquals("baru.jpg", transactions.findById(first.getId()).orElseThrow().getProofPath());

        assertTrue(transactions.deleteById(first.getId()));
        assertFalse(transactions.deleteById(first.getId()));
        assertTrue(transactions.findById(first.getId()).isEmpty());
    }
}
