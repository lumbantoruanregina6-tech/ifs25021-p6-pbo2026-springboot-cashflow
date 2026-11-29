package org.delcom.ifs25021springbootcashflow.domain.entity;

import java.util.Comparator;

/** Opsi pengurutan daftar transaksi. Default UI: NEWEST_FIRST. */
public enum SortOption {
    NEWEST_FIRST("Terbaru",
            Comparator.comparing(Transaction::getCreatedAt)
                    .thenComparingInt(Transaction::getId).reversed()),
    OLDEST_FIRST("Terlama",
            Comparator.comparing(Transaction::getCreatedAt)
                    .thenComparingInt(Transaction::getId)),
    AMOUNT_HIGHEST("Jumlah Terbesar",
            Comparator.comparingLong(Transaction::getAmount).reversed()),
    AMOUNT_LOWEST("Jumlah Terkecil",
            Comparator.comparingLong(Transaction::getAmount)),
    DESCRIPTION_AZ("Keterangan A-Z",
            Comparator.comparing(Transaction::getDescription, String.CASE_INSENSITIVE_ORDER));

    private final String label;
    private final Comparator<Transaction> comparator;

    SortOption(String label, Comparator<Transaction> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String label() {
        return label;
    }

    public Comparator<Transaction> comparator() {
        return comparator;
    }
}
