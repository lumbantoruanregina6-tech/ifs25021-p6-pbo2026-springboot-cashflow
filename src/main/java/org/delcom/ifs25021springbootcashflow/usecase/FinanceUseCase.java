package org.delcom.ifs25021springbootcashflow.usecase;

import org.delcom.ifs25021springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25021springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25021springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25021springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25021springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25021springbootcashflow.domain.repository.ITransactionRepository;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Proses bisnis catatan keuangan. Tanpa komponen UI / System.out. */
public class FinanceUseCase {

    /** Ringkasan: jumlah transaksi, total pemasukan, total pengeluaran. */
    public record Summary(int count, long income, long expense) {
        public long balance() {
            return income - expense;
        }
    }

    private final ITransactionRepository transactions;

    public FinanceUseCase(ITransactionRepository transactions) {
        this.transactions = transactions;
    }

    /** Ubah teks jumlah menjadi angka bulat (hanya digit). */
    public static long parseAmount(String text) throws ValidationException {
        String t = Objects.toString(text, "").trim();
        if (!t.matches("\\d{1,15}")) {
            throw new ValidationException("Jumlah harus berupa angka bulat positif (tanpa titik/koma)");
        }
        return Long.parseLong(t);
    }

    public Transaction addTransaction(int userId, String description, String amountText,
                                      TransactionType type, String proofPath) throws DomainException {
        return addTransaction(userId, description, parseAmount(amountText), type, proofPath);
    }

    public Transaction addTransaction(int userId, String description, long amount,
                                      TransactionType type, String proofPath) throws DomainException {
        validateId(userId);
        String desc = Objects.toString(description, "").trim();
        if (desc.isEmpty()) throw new ValidationException("Keterangan wajib diisi");
        if (amount <= 0) throw new ValidationException("Jumlah harus lebih dari 0");
        if (type == null) throw new ValidationException("Tipe transaksi wajib dipilih");
        String proof = Objects.toString(proofPath, "").isBlank() ? null : proofPath;
        return transactions.save(userId, desc, amount, type, proof);
    }

    /** Default: semua tipe, terbaru di atas. */
    public List<Transaction> listTransactions(int userId, String keyword,
                                              TransactionTypeFilter filter, SortOption sort) throws DomainException {
        validateId(userId);
        String kw = Objects.toString(keyword, "").trim().toLowerCase(Locale.ROOT);
        TransactionTypeFilter f = Objects.requireNonNullElse(filter, TransactionTypeFilter.ALL);
        SortOption s = Objects.requireNonNullElse(sort, SortOption.NEWEST_FIRST);
        return transactions.findByUserId(userId).stream()
                .filter(f::matches)
                .filter(t -> kw.isEmpty() || t.getDescription().toLowerCase(Locale.ROOT).contains(kw))
                .sorted(s.comparator())
                .toList();
    }

    public Summary getSummary(int userId) throws DomainException {
        validateId(userId);
        List<Transaction> all = transactions.findByUserId(userId);
        long income = all.stream().filter(t -> t.getType() == TransactionType.INCOME).mapToLong(Transaction::getAmount).sum();
        long expense = all.stream().filter(t -> t.getType() == TransactionType.EXPENSE).mapToLong(Transaction::getAmount).sum();
        return new Summary(all.size(), income, expense);
    }

    public long getBalance(int userId) throws DomainException {
        return getSummary(userId).balance();
    }

    public Transaction getTransaction(int userId, int id) throws DomainException {
        validateId(userId);
        validateId(id);
        Transaction t = transactions.findById(id).orElseThrow(() -> new EntityNotFoundException("Transaksi", id));
        if (t.getUserId() != userId) throw new ValidationException("Transaksi bukan milik Anda");
        return t;
    }

    public void deleteTransaction(int userId, int id) throws DomainException {
        getTransaction(userId, id);
        transactions.deleteById(id);
    }

    public Transaction updateProof(int userId, int id, String proofPath) throws DomainException {
        Transaction t = getTransaction(userId, id);
        t.setProofPath(proofPath);
        return transactions.save(t);
    }

    private static void validateId(int id) throws ValidationException {
        if (id <= 0) throw new ValidationException("ID tidak valid");
    }
}
