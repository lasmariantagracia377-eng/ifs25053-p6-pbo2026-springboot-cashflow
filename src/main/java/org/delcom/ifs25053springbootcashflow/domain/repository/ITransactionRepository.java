package org.delcom.ifs25053springbootcashflow.domain.repository;

import org.delcom.ifs25053springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25053springbootcashflow.domain.entity.TransactionType;
import java.util.List;

public interface ITransactionRepository extends IRepository<Transaction, Integer> {
    Transaction create(int userId, String description, long amount, TransactionType type, String proofPath);
    List<Transaction> findByUserId(int userId);
}