package org.delcom.ifs25034springbootcashflow.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25034springbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.ifs25034springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25034springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25034springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25034springbootcashflow.domain.repository.IFinanceAiService;
import java.util.List;
import org.junit.jupiter.api.Test;

class FinanceAiUseCaseTest {

    private final FinanceUseCase finance = new FinanceUseCase(new TransactionRepository());

    @Test
    void generateReturnsItemsFromAi() throws Exception {
        FinanceAiUseCase useCase = new FinanceAiUseCase(new InMemoryFinanceAiService(), finance);
        List<AiGeneratedTransaction> result = useCase.generateTransactions("  beli kopi  ");
        assertEquals(2, result.size());
        assertEquals("beli kopi", result.get(0).description());
    }

    @Test
    void generateRejectsBlankPromptAndEmptyResult() {
        FinanceAiUseCase stub = new FinanceAiUseCase(new InMemoryFinanceAiService(), finance);
        assertThrows(ValidationException.class, () -> stub.generateTransactions(null));
        assertThrows(ValidationException.class, () -> stub.generateTransactions("   "));
        IFinanceAiService empty = prompt -> List.of();
        FinanceAiUseCase useCase = new FinanceAiUseCase(empty, finance);
        assertThrows(ValidationException.class, () -> useCase.generateTransactions("apa saja"));
    }

    @Test
    void saveGeneratedPersistsAllItems() throws Exception {
        FinanceAiUseCase useCase = new FinanceAiUseCase(new InMemoryFinanceAiService(), finance);
        List<Transaction> saved = useCase.saveGeneratedTransactions(1, useCase.generateTransactions("makan"));
        assertEquals(2, saved.size());
        assertEquals(4985000, finance.getBalance(1));
        List<AiGeneratedTransaction> invalid = List.of(new AiGeneratedTransaction("Nol", 0, TransactionType.INCOME));
        assertThrows(ValidationException.class, () -> useCase.saveGeneratedTransactions(1, invalid));
    }
}
