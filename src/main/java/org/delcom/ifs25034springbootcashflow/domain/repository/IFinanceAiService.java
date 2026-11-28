package org.delcom.ifs25034springbootcashflow.domain.repository;

import org.delcom.ifs25034springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import java.util.List;

/** Port AI: ubah catatan teks bebas menjadi daftar transaksi. */
public interface IFinanceAiService {

    List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException;
}
