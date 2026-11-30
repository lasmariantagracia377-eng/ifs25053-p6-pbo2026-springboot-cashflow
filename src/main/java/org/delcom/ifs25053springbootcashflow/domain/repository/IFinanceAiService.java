package org.delcom.ifs25053springbootcashflow.domain.repository;

import org.delcom.ifs25053springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import java.util.List;

public interface IFinanceAiService {
    List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException;
}
