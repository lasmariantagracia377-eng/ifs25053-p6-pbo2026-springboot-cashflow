package org.delcom.ifs25053springbootcashflow.domain.entity;

import java.time.LocalDateTime;

public record Transaction(int id, int userId, String description, long amount,
                          TransactionType type, String proofPath, LocalDateTime createdAt) {
    public boolean isIncome() { return type == TransactionType.INCOME; }

    public Transaction withId(int newId) {
        return new Transaction(newId, userId, description, amount, type, proofPath, createdAt);
    }
}