package org.delcom.ifs25021springbootcashflow.domain.repository;

import org.delcom.ifs25021springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;

import java.util.List;

/** Port AI: ubah catatan bebas menjadi daftar transaksi. */
public interface IFinanceAiService {
    List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException;
}
