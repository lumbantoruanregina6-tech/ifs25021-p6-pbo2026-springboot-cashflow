package org.delcom.ifs25021springbootcashflow.usecase;

import org.delcom.ifs25021springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25021springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IFinanceAiService;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Generate transaksi dari prompt lewat port AI, lalu simpan hasilnya. */
public class FinanceAiUseCase {
    private final IFinanceAiService ai;
    private final FinanceUseCase finance;

    public FinanceAiUseCase(IFinanceAiService ai, FinanceUseCase finance) {
        this.ai = ai;
        this.finance = finance;
    }

    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        String p = Objects.toString(prompt, "").trim();
        if (p.isEmpty()) throw new ValidationException("Prompt wajib diisi");
        return ai.generateTransactions(p);
    }

    public List<Transaction> saveGeneratedTransactions(int userId, List<AiGeneratedTransaction> items)
            throws DomainException {
        if (Objects.requireNonNullElse(items, List.<AiGeneratedTransaction>of()).isEmpty()) {
            throw new ValidationException("Tidak ada transaksi untuk disimpan");
        }
        List<Transaction> saved = new ArrayList<>();
        for (AiGeneratedTransaction item : items) {
            saved.add(finance.addTransaction(userId, item.description(), item.amount(), item.type(), null));
        }
        return saved;
    }
}
