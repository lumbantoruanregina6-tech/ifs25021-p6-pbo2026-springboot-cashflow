package org.delcom.ifs25021springbootcashflow.adapter.presenter;

import org.delcom.ifs25021springbootcashflow.domain.entity.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Format uang, tanggal, dan pesan notifikasi (bukan tanggung jawab entity). */
public class FinancePresenter {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    /** Contoh: Rp 1,000,000.00 */
    public String formatMoney(long amount) {
        String sign = amount < 0 ? "-" : "";
        return sign + "Rp " + String.format(Locale.US, "%,.2f", BigDecimal.valueOf(amount).abs());
    }

    /** Contoh: [1] Gaji | Rp 5,000,000.00 | [Pemasukan] */
    public String formatTransaction(Transaction t) {
        return "[" + t.getId() + "] " + t.getDescription() + " | " + formatMoney(t.getAmount())
                + " | [" + t.getType().label() + "]";
    }

    /** Contoh: Saldo: Rp 4,975,000.00 */
    public String formatBalance(long balance) {
        return "Saldo: " + formatMoney(balance);
    }

    public String formatDate(LocalDateTime dateTime) {
        return DATE.format(dateTime);
    }

    public String addedMessage(Transaction t) {
        return "Transaksi ditambahkan: " + formatTransaction(t);
    }

    public String deletedMessage(int id) {
        return "Transaksi " + id + " dihapus";
    }

    public String generatedMessage(int count) {
        return count + " transaksi dari AI berhasil disimpan";
    }
}
