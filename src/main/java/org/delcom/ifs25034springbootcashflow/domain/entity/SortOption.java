package org.delcom.ifs25034springbootcashflow.domain.entity;

import java.util.Comparator;

/** Opsi pengurutan transaksi. Default UI: NEWEST_FIRST (terbaru di atas). */
public enum SortOption {
    NEWEST_FIRST("Terbaru",
            Comparator.comparing(Transaction::getCreatedAt).thenComparing(Transaction::getId).reversed()),
    OLDEST_FIRST("Terlama",
            Comparator.comparing(Transaction::getCreatedAt).thenComparing(Transaction::getId)),
    AMOUNT_HIGHEST("Jumlah terbesar",
            Comparator.comparingLong(Transaction::getAmount).reversed()),
    AMOUNT_LOWEST("Jumlah terkecil",
            Comparator.comparingLong(Transaction::getAmount)),
    DESCRIPTION_AZ("Keterangan A-Z",
            Comparator.comparing(Transaction::getDescription, String.CASE_INSENSITIVE_ORDER)),
    TYPE("Tipe (pemasukan dulu)",
            Comparator.comparing(Transaction::getType));

    private final String label;
    private final Comparator<Transaction> comparator;

    SortOption(String label, Comparator<Transaction> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String label() { return label; }

    public Comparator<Transaction> comparator() { return comparator; }
}
