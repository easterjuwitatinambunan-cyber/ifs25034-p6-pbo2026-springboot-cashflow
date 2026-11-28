package org.delcom.ifs25034springbootcashflow.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25034springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class FinancePresenterTest {

    private final FinancePresenter presenter = new FinancePresenter();
    private final Transaction tx = new Transaction(7, 1, "Gaji", 1000000, TransactionType.INCOME, null,
            LocalDateTime.of(2026, 3, 5, 14, 7));

    @Test
    void formatsMoneyWithThousandsAndTwoDecimals() {
        assertEquals("Rp 1,000,000.00", presenter.formatMoney(1000000));
        assertEquals("Rp 0.00", presenter.formatMoney(0));
        assertEquals("Rp -25,000.00", presenter.formatMoney(-25000));
    }

    @Test
    void formatsTransactionBalanceAndMessage() {
        assertEquals("[7] Gaji | Rp 1,000,000.00 | [Pemasukan]", presenter.formatTransaction(tx));
        assertEquals("Saldo: Rp 4,975,000.00", presenter.formatBalance(4975000));
        assertEquals("Pemasukan Rp 1,000,000.00 berhasil dicatat", presenter.addedMessage(tx));
    }

    @Test
    void formatsDate() {
        String text = presenter.formatDate(tx.getCreatedAt());
        assertTrue(text.startsWith("05 "));
        assertTrue(text.endsWith("2026 14:07"));
    }
}
