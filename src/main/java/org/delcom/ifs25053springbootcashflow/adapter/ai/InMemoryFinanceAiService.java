package org.delcom.ifs25053springbootcashflow.adapter.ai;

import org.delcom.ifs25053springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25053springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.repository.IFinanceAiService;
import java.util.List;

public class InMemoryFinanceAiService implements IFinanceAiService {
    private final boolean fail;

    public InMemoryFinanceAiService() { this(false); }

    public InMemoryFinanceAiService(boolean fail) { this.fail = fail; }

    @Override
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (fail) throw new DomainException("AI tidak tersedia");
        return List.of(
                new AiGeneratedTransaction("Pemasukan: " + prompt, 1_000_000, TransactionType.INCOME),
                new AiGeneratedTransaction("Pengeluaran: " + prompt, 250_000, TransactionType.EXPENSE));
    }
}