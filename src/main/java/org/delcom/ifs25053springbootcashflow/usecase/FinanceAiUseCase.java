package org.delcom.ifs25053springbootcashflow.usecase;

import org.delcom.ifs25053springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25053springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25053springbootcashflow.domain.repository.IFinanceAiService;
import java.util.ArrayList;
import java.util.List;

public class FinanceAiUseCase {
    private final IFinanceAiService ai;
    private final FinanceUseCase finance;

    public FinanceAiUseCase(IFinanceAiService ai, FinanceUseCase finance) {
        this.ai = ai;
        this.finance = finance;
    }

    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (prompt == null || prompt.isBlank()) throw new ValidationException("Prompt wajib diisi");
        return ai.generateTransactions(prompt.trim());
    }

    public List<Transaction> saveGeneratedTransactions(int userId, List<AiGeneratedTransaction> items)
            throws DomainException {
        if (items == null || items.isEmpty()) throw new ValidationException("Tidak ada transaksi untuk disimpan");
        List<Transaction> saved = new ArrayList<>();
        for (AiGeneratedTransaction i : items) {
            saved.add(finance.addTransaction(userId, i.description(), i.amount(), i.type(), null));
        }
        return saved;
    }
}