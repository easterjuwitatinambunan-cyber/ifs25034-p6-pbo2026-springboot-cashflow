package org.delcom.ifs25034springbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25034springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25034springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25034springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25034springbootcashflow.domain.exception.ValidationException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FinanceUseCaseTest {

    private FinanceUseCase finance;

    @BeforeEach
    void setUp() {
        finance = new FinanceUseCase(new TransactionRepository());
    }

    @Test
    void addTransactionFromTextAndNumber() throws Exception {
        Transaction a = finance.addTransaction(1, "  Gaji  ", " 5000000 ", TransactionType.INCOME, "b.png");
        assertEquals(1, a.getId());
        assertEquals("Gaji", a.getDescription());
        assertEquals(5000000, a.getAmount());
        assertEquals("b.png", a.getProofPath());
        Transaction b = finance.addTransaction(1, "Makan", 25000, TransactionType.EXPENSE, null);
        assertEquals(2, b.getId());
    }

    @Test
    void addTransactionValidation() {
        assertThrows(ValidationException.class, () -> finance.addTransaction(0, "x", 1, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, null, 1, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "  ", 1, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", 0, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", -5, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", 1, null, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", "", TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", null, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", "12a", TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> finance.addTransaction(1, "x", "-3", TransactionType.INCOME, null));
    }

    @Test
    void listFiltersSearchesAndSorts() throws Exception {
        finance.addTransaction(1, "Gaji bulanan", 5000000, TransactionType.INCOME, null);
        finance.addTransaction(1, "Makan siang", 25000, TransactionType.EXPENSE, null);
        finance.addTransaction(1, "Makan malam", 50000, TransactionType.EXPENSE, null);
        finance.addTransaction(2, "Milik orang lain", 1, TransactionType.INCOME, null);

        assertEquals(3, finance.listTransactions(1).size());
        List<Transaction> makan = finance.listTransactions(1, " MAKAN ", TransactionTypeFilter.ALL, SortOption.AMOUNT_HIGHEST);
        assertEquals(List.of("Makan malam", "Makan siang"), makan.stream().map(Transaction::getDescription).toList());
        assertEquals(1, finance.listTransactions(1, null, TransactionTypeFilter.INCOME, SortOption.NEWEST_FIRST).size());
        assertEquals(0, finance.listTransactions(1, "tidak ada", TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST).size());
        assertEquals(0, finance.listTransactions(99).size());
    }

    @Test
    void getAndDeleteTransaction() throws Exception {
        Transaction t = finance.addTransaction(1, "Gaji", 100, TransactionType.INCOME, "bukti.png");
        assertSame(t, finance.getTransaction(t.getId()));
        assertThrows(ValidationException.class, () -> finance.getTransaction(0));
        assertThrows(EntityNotFoundException.class, () -> finance.getTransaction(99));
        assertThrows(ValidationException.class, () -> finance.deleteTransaction(2, t.getId()));
        Transaction removed = finance.deleteTransaction(1, t.getId());
        assertEquals("bukti.png", removed.getProofPath());
        assertThrows(EntityNotFoundException.class, () -> finance.getTransaction(t.getId()));
    }

    @Test
    void summaryAndBalance() throws Exception {
        finance.addTransaction(1, "Gaji", 5000000, TransactionType.INCOME, null);
        finance.addTransaction(1, "Sewa", 25000, TransactionType.EXPENSE, null);
        FinanceUseCase.Summary summary = finance.getSummary(1);
        assertEquals(2, summary.count());
        assertEquals(5000000, summary.income());
        assertEquals(25000, summary.expense());
        assertEquals(4975000, summary.balance());
        assertEquals(4975000, finance.getBalance(1));
        assertEquals(0, finance.getBalance(2));
    }
}
