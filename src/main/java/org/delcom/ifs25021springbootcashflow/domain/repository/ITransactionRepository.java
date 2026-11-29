package org.delcom.ifs25021springbootcashflow.domain.repository;

import org.delcom.ifs25021springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25021springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;

import java.util.List;

public interface ITransactionRepository extends IRepository<Transaction, Integer> {
    /** Buat transaksi baru milik userId; id dan createdAt dibuat oleh repository. */
    Transaction save(int userId, String description, long amount,
                     TransactionType type, String proofPath) throws DomainException;

    List<Transaction> findByUserId(int userId) throws DomainException;
}
