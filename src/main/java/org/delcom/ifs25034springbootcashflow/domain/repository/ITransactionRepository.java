package org.delcom.ifs25034springbootcashflow.domain.repository;

import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import java.util.List;

public interface ITransactionRepository extends IRepository<Transaction, Integer> {

    /** Transaksi milik satu pengguna, terbaru di atas. */
    List<Transaction> findByUserId(int userId);
}
