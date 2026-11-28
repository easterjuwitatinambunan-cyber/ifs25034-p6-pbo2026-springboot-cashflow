package org.delcom.ifs25034springbootcashflow.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25034springbootcashflow.domain.entity.*;
import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25034springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25034springbootcashflow.domain.exception.ValidationException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EntityTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 1, 1, 10, 0);

    private static Transaction tx(int id, LocalDateTime at, long amount, String desc, TransactionType type) {
        return new Transaction(id, 1, desc, amount, type, null, at);
    }

    private static List<Integer> order(SortOption option, List<Transaction> items) {
        List<Transaction> copy = new ArrayList<>(items);
        copy.sort(option.comparator());
        return copy.stream().map(Transaction::getId).toList();
    }

    @Test
    void transactionGettersSettersAndSignedAmount() {
        Transaction income = new Transaction(null, 7, "Gaji", 500, TransactionType.INCOME, null, T0);
        income.setId(3);
        income.setProofPath("bukti.png");
        assertEquals(3, income.getId());
        assertEquals(7, income.getUserId());
        assertEquals("Gaji", income.getDescription());
        assertEquals(500, income.getAmount());
        assertEquals(TransactionType.INCOME, income.getType());
        assertEquals("bukti.png", income.getProofPath());
        assertEquals(T0, income.getCreatedAt());
        assertEquals(500, income.signedAmount());
        assertEquals(-200, tx(1, T0, 200, "Makan", TransactionType.EXPENSE).signedAmount());
    }

    @Test
    void userGettersAndSetters() {
        User user = new User(null, "ifs25034", "hash", "Easter", Role.USER, null);
        user.setId(9);
        user.setPasswordHash("hash2");
        user.setFullName("Easter J");
        user.setPhotoPath("foto.png");
        assertEquals(9, user.getId());
        assertEquals("ifs25034", user.getUsername());
        assertEquals("hash2", user.getPasswordHash());
        assertEquals("Easter J", user.getFullName());
        assertEquals(Role.USER, user.getRole());
        assertEquals("foto.png", user.getPhotoPath());
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
    }

    @Test
    void typeLabelsAndAiRecord() {
        assertEquals("Pemasukan", TransactionType.INCOME.label());
        assertEquals("Pengeluaran", TransactionType.EXPENSE.label());
        AiGeneratedTransaction ai = new AiGeneratedTransaction("Kopi", 12000, TransactionType.EXPENSE);
        assertEquals("Kopi", ai.description());
        assertEquals(12000, ai.amount());
        assertEquals(TransactionType.EXPENSE, ai.type());
    }

    @Test
    void sortOptionsOrderCorrectly() {
        Transaction a = tx(1, T0, 300, "beta", TransactionType.EXPENSE);
        Transaction b = tx(2, T0.plusHours(1), 100, "Alpha", TransactionType.INCOME);
        Transaction c = tx(3, T0, 200, "gamma", TransactionType.INCOME); // waktu sama dengan a
        List<Transaction> items = List.of(a, b, c);

        assertEquals(List.of(2, 3, 1), order(SortOption.NEWEST_FIRST, items));
        assertEquals(List.of(1, 3, 2), order(SortOption.OLDEST_FIRST, items));
        assertEquals(List.of(1, 3, 2), order(SortOption.AMOUNT_HIGHEST, items));
        assertEquals(List.of(2, 3, 1), order(SortOption.AMOUNT_LOWEST, items));
        assertEquals(List.of(2, 1, 3), order(SortOption.DESCRIPTION_AZ, items));
        assertEquals(List.of(2, 3, 1), order(SortOption.TYPE, items));
        for (SortOption option : SortOption.values()) {
            assertFalse(option.label().isBlank());
        }
        assertTrue(SortOption.values().length >= 4);
    }

    @Test
    void typeFilterMatches() {
        Transaction in = tx(1, T0, 10, "a", TransactionType.INCOME);
        Transaction out = tx(2, T0, 10, "b", TransactionType.EXPENSE);
        assertTrue(TransactionTypeFilter.ALL.matches(in));
        assertTrue(TransactionTypeFilter.ALL.matches(out));
        assertTrue(TransactionTypeFilter.INCOME.matches(in));
        assertFalse(TransactionTypeFilter.INCOME.matches(out));
        assertTrue(TransactionTypeFilter.EXPENSE.matches(out));
        assertFalse(TransactionTypeFilter.EXPENSE.matches(in));
        assertEquals("Semua", TransactionTypeFilter.ALL.label());
    }

    @Test
    void exceptionsCarryMessages() {
        DomainException base = new DomainException("dasar", new RuntimeException("akar"));
        assertEquals("dasar", base.getMessage());
        assertEquals("akar", base.getCause().getMessage());
        assertTrue(new EntityNotFoundException("Transaksi", 5).getMessage().contains("ID 5"));
        assertEquals("salah", new ValidationException("salah").getMessage());
    }
}
