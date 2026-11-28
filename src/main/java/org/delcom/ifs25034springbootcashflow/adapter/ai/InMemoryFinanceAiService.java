package org.delcom.ifs25034springbootcashflow.adapter.ai;

import org.delcom.ifs25034springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25034springbootcashflow.domain.repository.IFinanceAiService;
import java.util.List;

/** Stub AI deterministik untuk unit test (tanpa jaringan). */
public class InMemoryFinanceAiService implements IFinanceAiService {

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) {
        return List.of(
                new AiGeneratedTransaction(prompt, 15000, TransactionType.EXPENSE),
                new AiGeneratedTransaction("Gaji bulanan", 5000000, TransactionType.INCOME));
    }
}
