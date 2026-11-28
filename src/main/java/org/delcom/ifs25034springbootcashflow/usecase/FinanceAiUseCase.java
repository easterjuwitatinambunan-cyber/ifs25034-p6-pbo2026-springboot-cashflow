package org.delcom.ifs25034springbootcashflow.usecase;

import org.delcom.ifs25034springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25034springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25034springbootcashflow.domain.repository.IFinanceAiService;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FinanceAiUseCase {

    private final IFinanceAiService ai;
    private final FinanceUseCase finance;

    public FinanceAiUseCase(IFinanceAiService ai, FinanceUseCase finance) {
        this.ai = ai;
        this.finance = finance;
    }

    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (Objects.toString(prompt, "").isBlank()) {
            throw new ValidationException("Catatan keuangan untuk AI wajib diisi");
        }
        List<AiGeneratedTransaction> result = ai.generateTransactions(prompt.trim());
        if (result.isEmpty()) {
            throw new ValidationException("AI tidak menghasilkan transaksi apa pun");
        }
        return result;
    }

    public List<Transaction> saveGeneratedTransactions(int userId, List<AiGeneratedTransaction> items)
            throws DomainException {
        List<Transaction> saved = new ArrayList<>();
        for (AiGeneratedTransaction item : items) {
            saved.add(finance.addTransaction(userId, item.description(), item.amount(), item.type(), null));
        }
        return saved;
    }
}
