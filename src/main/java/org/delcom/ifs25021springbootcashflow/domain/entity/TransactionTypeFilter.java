package org.delcom.ifs25021springbootcashflow.domain.entity;

/** Filter daftar transaksi berdasarkan tipe. */
public enum TransactionTypeFilter {
    ALL("Semua"),
    INCOME("Pemasukan"),
    EXPENSE("Pengeluaran");

    private final String label;

    TransactionTypeFilter(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public boolean matches(Transaction transaction) {
        TransactionType type = transaction.getType();
        return this == ALL || (this == INCOME ? type == TransactionType.INCOME : type == TransactionType.EXPENSE);
    }
}
