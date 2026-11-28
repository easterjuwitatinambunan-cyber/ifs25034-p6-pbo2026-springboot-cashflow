package org.delcom.ifs25034springbootcashflow.adapter.ai;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import org.junit.jupiter.api.Test;

class InMemoryFinanceAiServiceTest {

    @Test
    void returnsDeterministicStub() {
        var result = new InMemoryFinanceAiService().generateTransactions("beli kopi");
        assertEquals(2, result.size());
        assertEquals("beli kopi", result.get(0).description());
        assertEquals(TransactionType.EXPENSE, result.get(0).type());
        assertEquals(TransactionType.INCOME, result.get(1).type());
    }
}
