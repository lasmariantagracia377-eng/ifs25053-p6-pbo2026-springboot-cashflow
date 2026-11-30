package org.delcom.ifs25053springbootcashflow.usecase;

import org.delcom.ifs25053springbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.ifs25053springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25053springbootcashflow.adapter.repository.UserRepository;
import org.delcom.ifs25053springbootcashflow.domain.entity.*;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.exception.EntityNotFoundException;
import org.delcom.ifs25053springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class UseCaseTest {

    @Test
    void auth() throws Exception {
        UserRepository repo = new UserRepository();
        AuthUseCase auth = new AuthUseCase(repo);
        User u = auth.register(" alice ", "secret", "Alice");
        assertEquals("alice", u.username());
        assertEquals(Role.USER, u.role());
        assertThrows(ValidationException.class, () -> auth.register(null, "secret", "A"));
        assertThrows(ValidationException.class, () -> auth.register("bob", "secret", null));
        assertThrows(ValidationException.class, () -> auth.register("bob", null, "Bob"));
        assertThrows(ValidationException.class, () -> auth.register("bob", "123", "Bob"));
        assertThrows(ValidationException.class, () -> auth.register("alice", "secret", "Alice"));

        assertEquals(u.id(), auth.login("alice", "secret").id());
        assertThrows(ValidationException.class, () -> auth.login("zzz", "secret"));
        assertThrows(ValidationException.class, () -> auth.login("alice", "salah"));
        assertThrows(ValidationException.class, () -> auth.login("alice", null));

        auth.ensureRootAdmin("admin", "admin");
        auth.ensureRootAdmin("admin", "admin");
        assertEquals(1, repo.findBy(User::isAdmin).size());
    }

    @Test
    void finance() throws Exception {
        FinanceUseCase f = new FinanceUseCase(new TransactionRepository());
        assertEquals(1500, f.parseAmount(" 1500 "));
        assertThrows(ValidationException.class, () -> f.parseAmount(null));
        assertThrows(ValidationException.class, () -> f.parseAmount("  "));
        assertThrows(ValidationException.class, () -> f.parseAmount("abc"));

        assertThrows(ValidationException.class, () -> f.addTransaction(0, "x", 10, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> f.addTransaction(1, null, 10, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> f.addTransaction(1, " ", 10, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> f.addTransaction(1, "x", 0, TransactionType.INCOME, null));
        assertThrows(ValidationException.class, () -> f.addTransaction(1, "x", 10, null, null));

        Transaction gaji = f.addTransaction(1, "  Gaji Bulanan ", 5_000_000, TransactionType.INCOME, null);
        assertEquals("Gaji Bulanan", gaji.description());
        Transaction makan = f.addTransaction(1, "Makan", 25_000, TransactionType.EXPENSE, "p.png");
        f.addTransaction(2, "Orang lain", 1, TransactionType.INCOME, null);

        assertEquals(List.of(makan, gaji), f.listTransactions(1));
        assertEquals(List.of(gaji), f.listTransactions(1, "gaji", null, null));
        assertEquals(List.of(makan), f.listTransactions(1, null, TransactionTypeFilter.EXPENSE, null));
        assertEquals(List.of(gaji, makan), f.listTransactions(1, "", TransactionTypeFilter.ALL, SortOption.OLDEST_FIRST));
        assertThrows(ValidationException.class, () -> f.listTransactions(0));

        FinanceUseCase.Summary s = f.getSummary(1);
        assertEquals(2, s.count());
        assertEquals(5_000_000, s.income());
        assertEquals(25_000, s.expense());
        assertEquals(4_975_000, s.balance());
        assertEquals(4_975_000, f.getBalance(1));
        assertThrows(ValidationException.class, () -> f.getSummary(-1));

        assertThrows(ValidationException.class, () -> f.deleteTransaction(1, 0));
        assertThrows(EntityNotFoundException.class, () -> f.deleteTransaction(1, 999));
        assertThrows(ValidationException.class, () -> f.deleteTransaction(2, gaji.id()));
        f.deleteTransaction(1, gaji.id());
        assertEquals(1, f.listTransactions(1).size());
    }

    @Test
    void financeAi() throws Exception {
        FinanceUseCase f = new FinanceUseCase(new TransactionRepository());
        FinanceAiUseCase ai = new FinanceAiUseCase(new InMemoryFinanceAiService(), f);
        assertThrows(ValidationException.class, () -> ai.generateTransactions(null));
        assertThrows(ValidationException.class, () -> ai.generateTransactions("  "));
        List<AiGeneratedTransaction> items = ai.generateTransactions(" catatan ");
        assertEquals(2, items.size());
        assertThrows(ValidationException.class, () -> ai.saveGeneratedTransactions(1, null));
        assertThrows(ValidationException.class, () -> ai.saveGeneratedTransactions(1, List.of()));
        assertEquals(2, ai.saveGeneratedTransactions(1, items).size());
        assertEquals(750_000, f.getBalance(1));

        FinanceAiUseCase broken = new FinanceAiUseCase(new InMemoryFinanceAiService(true), f);
        assertThrows(DomainException.class, () -> broken.generateTransactions("x"));
    }

    @Test
    void users() throws Exception {
        UserRepository repo = new UserRepository();
        UserUseCase uc = new UserUseCase(repo);
        User u = new AuthUseCase(repo).register("alice", "secret", "Alice");
        assertEquals(1, uc.listUsers().size());
        assertEquals("alice", uc.getUser(u.id()).username());
        assertThrows(EntityNotFoundException.class, () -> uc.getUser(99));

        assertThrows(ValidationException.class, () -> uc.updateProfile(u.id(), null, null));
        String oldHash = u.passwordHash();
        assertEquals(oldHash, uc.updateProfile(u.id(), "Alice B", null).passwordHash());
        assertEquals(oldHash, uc.updateProfile(u.id(), "Alice B", "  ").passwordHash());
        assertThrows(ValidationException.class, () -> uc.updateProfile(u.id(), "Alice B", "12"));
        User changed = uc.updateProfile(u.id(), "Alice C", "newpass");
        assertEquals("Alice C", changed.fullName());
        assertNotEquals(oldHash, changed.passwordHash());
        assertEquals("f.png", uc.updatePhoto(u.id(), "f.png").photoPath());
        assertThrows(EntityNotFoundException.class, () -> uc.updatePhoto(99, "x.png"));
    }
}