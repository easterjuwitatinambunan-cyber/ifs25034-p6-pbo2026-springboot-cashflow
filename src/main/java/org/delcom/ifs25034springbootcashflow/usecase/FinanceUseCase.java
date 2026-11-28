package org.delcom.ifs25034springbootcashflow.usecase;

import org.delcom.ifs25034springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25034springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25034springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25034springbootcashflow.domain.repository.ITransactionRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class FinanceUseCase {

    /** Ringkasan keuangan satu pengguna. */
    public record Summary(int count, long income, long expense) {
        public long balance() {
            return income - expense;
        }
    }

    private final ITransactionRepository transactions;

    public FinanceUseCase(ITransactionRepository transactions) {
        this.transactions = transactions;
    }

    public Transaction addTransaction(int userId, String description, String amountText,
                                      TransactionType type, String proofPath) throws ValidationException {
        return addTransaction(userId, description, parseAmount(amountText), type, proofPath);
    }

    public Transaction addTransaction(int userId, String description, long amount,
                                      TransactionType type, String proofPath) throws ValidationException {
        if (userId <= 0) {
            throw new ValidationException("ID pengguna tidak valid");
        }
        if (Objects.toString(description, "").isBlank()) {
            throw new ValidationException("Keterangan wajib diisi");
        }
        if (amount <= 0) {
            throw new ValidationException("Jumlah harus lebih dari 0");
        }
        if (type == null) {
            throw new ValidationException("Tipe transaksi wajib dipilih");
        }
        return transactions.save(new Transaction(null, userId, description.trim(), amount,
                type, proofPath, LocalDateTime.now()));
    }

    public long parseAmount(String text) throws ValidationException {
        String clean = Objects.toString(text, "").trim();
        if (clean.isEmpty()) {
            throw new ValidationException("Jumlah wajib diisi");
        }
        try {
            return Long.parseLong(clean);
        } catch (NumberFormatException e) {
            throw new ValidationException("Jumlah harus berupa angka bulat");
        }
    }

    public List<Transaction> listTransactions(int userId) {
        return listTransactions(userId, "", TransactionTypeFilter.ALL, SortOption.NEWEST_FIRST);
    }

    public List<Transaction> listTransactions(int userId, String keyword,
                                              TransactionTypeFilter filter, SortOption sort) {
        String key = Objects.toString(keyword, "").trim().toLowerCase(Locale.ROOT);
        return transactions.findByUserId(userId).stream()
                .filter(t -> key.isEmpty() || t.getDescription().toLowerCase(Locale.ROOT).contains(key))
                .filter(filter::matches)
                .sorted(sort.comparator())
                .toList();
    }

    public Transaction getTransaction(int id) throws DomainException {
        if (id <= 0) {
            throw new ValidationException("ID transaksi tidak valid");
        }
        return transactions.findById(id).orElseThrow(() -> new EntityNotFoundException("Transaksi", id));
    }

    /** Hapus transaksi milik userId; mengembalikan transaksi yang dihapus (untuk membersihkan file bukti). */
    public Transaction deleteTransaction(int userId, int id) throws DomainException {
        Transaction transaction = getTransaction(id);
        if (transaction.getUserId() != userId) {
            throw new ValidationException("Transaksi ini bukan milik Anda");
        }
        transactions.deleteById(id);
        return transaction;
    }

    public Summary getSummary(int userId) {
        List<Transaction> all = transactions.findByUserId(userId);
        long income = all.stream().filter(t -> t.getType() == TransactionType.INCOME)
                .mapToLong(Transaction::getAmount).sum();
        long expense = all.stream().filter(t -> t.getType() == TransactionType.EXPENSE)
                .mapToLong(Transaction::getAmount).sum();
        return new Summary(all.size(), income, expense);
    }

    public long getBalance(int userId) {
        return getSummary(userId).balance();
    }
}
