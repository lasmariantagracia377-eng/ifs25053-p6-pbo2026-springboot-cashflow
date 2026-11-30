package org.delcom.ifs25053springbootcashflow.usecase;

import org.delcom.ifs25053springbootcashflow.domain.entity.*;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25053springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25053springbootcashflow.domain.repository.ITransactionRepository;
import java.util.List;
import java.util.Locale;

public class FinanceUseCase {
    public record Summary(int count, long income, long expense) {
        public long balance() { return income - expense; }
    }

    private final ITransactionRepository repo;

    public FinanceUseCase(ITransactionRepository repo) { this.repo = repo; }

    public long parseAmount(String text) throws ValidationException {
        if (text == null || text.isBlank()) throw new ValidationException("Jumlah wajib diisi");
        try {
            return Long.parseLong(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Jumlah harus berupa angka");
        }
    }

    public Transaction addTransaction(int userId, String description, long amount,
                                      TransactionType type, String proofPath) throws DomainException {
        checkUser(userId);
        if (description == null || description.isBlank()) throw new ValidationException("Keterangan wajib diisi");
        if (amount <= 0) throw new ValidationException("Jumlah harus lebih dari 0");
        if (type == null) throw new ValidationException("Tipe transaksi wajib dipilih");
        return repo.create(userId, description.trim(), amount, type, proofPath);
    }

    public void deleteTransaction(int userId, int transactionId) throws DomainException {
        if (transactionId <= 0) throw new ValidationException("ID transaksi tidak valid");
        Transaction t = repo.findById(transactionId)
                .orElseThrow(() -> new EntityNotFoundException("Transaksi", transactionId));
        if (t.userId() != userId) throw new ValidationException("Transaksi bukan milik Anda");
        repo.deleteById(transactionId);
    }

    public List<Transaction> listTransactions(int userId) throws DomainException {
        return listTransactions(userId, null, null, null);
    }

    public List<Transaction> listTransactions(int userId, String keyword, TransactionTypeFilter filter,
                                              SortOption sort) throws DomainException {
        checkUser(userId);
        String k = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        TransactionTypeFilter f = filter == null ? TransactionTypeFilter.ALL : filter;
        SortOption s = sort == null ? SortOption.NEWEST_FIRST : sort;
        return repo.findByUserId(userId).stream()
                .filter(f::matches)
                .filter(t -> k.isEmpty() || t.description().toLowerCase(Locale.ROOT).contains(k))
                .sorted(s.comparator())
                .toList();
    }

    public Summary getSummary(int userId) throws DomainException {
        checkUser(userId);
        long income = 0;
        long expense = 0;
        List<Transaction> all = repo.findByUserId(userId);
        for (Transaction t : all) {
            if (t.isIncome()) income += t.amount(); else expense += t.amount();
        }
        return new Summary(all.size(), income, expense);
    }

    public long getBalance(int userId) throws DomainException { return getSummary(userId).balance(); }

    private static void checkUser(int userId) throws ValidationException {
        if (userId <= 0) throw new ValidationException("ID pengguna tidak valid");
    }
}