package org.delcom.ifs25053springbootcashflow.adapter.repository;

import org.delcom.ifs25053springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25053springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25053springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25053springbootcashflow.domain.repository.ITransactionRepository;
import java.time.LocalDateTime;
import java.util.List;

public class TransactionRepository extends InMemoryRepository<Transaction> implements ITransactionRepository {
    @Override protected int idOf(Transaction t) { return t.id(); }

    @Override protected Transaction withId(Transaction t, int id) { return t.withId(id); }

    @Override
    public Transaction create(int userId, String description, long amount, TransactionType type, String proofPath) {
        return save(new Transaction(0, userId, description, amount, type, proofPath, LocalDateTime.now()));
    }

    @Override
    public List<Transaction> findByUserId(int userId) {
        return findBy(t -> t.userId() == userId).stream().sorted(SortOption.NEWEST_FIRST.comparator()).toList();
    }
}