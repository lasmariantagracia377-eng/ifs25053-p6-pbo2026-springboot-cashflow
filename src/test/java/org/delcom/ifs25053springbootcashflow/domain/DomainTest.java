package org.delcom.ifs25053springbootcashflow.domain;

import org.delcom.ifs25053springbootcashflow.domain.entity.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DomainTest {

    @Test
    void hasher() {
        String h = PasswordHasher.hash("abc");
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", h);
        assertTrue(PasswordHasher.matches("abc", h));
        assertFalse(PasswordHasher.matches("abd", h));
        assertThrows(IllegalStateException.class, () -> PasswordHasher.hash("x", "NOPE"));
    }

    @Test
    void userAndTransactionRecords() {
        User u = new User(1, "alice", "h", "Alice", Role.USER, null);
        assertEquals(1, u.id());
        assertEquals("alice", u.username());
        assertEquals("h", u.passwordHash());
        assertEquals("Alice", u.fullName());
        assertEquals(Role.USER, u.role());
        assertNull(u.photoPath());
        assertFalse(u.isAdmin());
        assertTrue(new User(2, "root", "h", "Root", Role.ADMIN, null).isAdmin());
        assertEquals(5, u.withId(5).id());
        assertEquals("B", u.withProfile("B", "h2").fullName());
        assertEquals("p.png", u.withPhoto("p.png").photoPath());

        LocalDateTime now = LocalDateTime.now();
        Transaction t = new Transaction(1, 2, "Gaji", 100, TransactionType.INCOME, "p.png", now);
        assertEquals(1, t.id());
        assertEquals(2, t.userId());
        assertEquals("Gaji", t.description());
        assertEquals(100, t.amount());
        assertEquals(TransactionType.INCOME, t.type());
        assertEquals("p.png", t.proofPath());
        assertEquals(now, t.createdAt());
        assertTrue(t.isIncome());
        assertEquals(9, t.withId(9).id());

        AiGeneratedTransaction ai = new AiGeneratedTransaction("x", 5, TransactionType.EXPENSE);
        assertEquals("x", ai.description());
        assertEquals(5, ai.amount());
        assertEquals(TransactionType.EXPENSE, ai.type());
        assertEquals("Pemasukan", TransactionType.INCOME.label());
        assertEquals("Pengeluaran", TransactionType.EXPENSE.label());
    }

    @Test
    void sortOptionsAndFilters() {
        LocalDateTime t0 = LocalDateTime.of(2026, 1, 1, 10, 0);
        Transaction a = new Transaction(1, 1, "Beta", 300, TransactionType.INCOME, null, t0);
        Transaction b = new Transaction(2, 1, "alpha", 100, TransactionType.EXPENSE, null, t0.plusDays(1));
        Transaction c = new Transaction(3, 1, "Gamma", 200, TransactionType.INCOME, null, t0.plusDays(2));

        assertEquals(List.of(c, b, a), sorted(SortOption.NEWEST_FIRST, a, b, c));
        assertEquals(List.of(a, b, c), sorted(SortOption.OLDEST_FIRST, c, b, a));
        assertEquals(List.of(a, c, b), sorted(SortOption.AMOUNT_HIGHEST, a, b, c));
        assertEquals(List.of(b, c, a), sorted(SortOption.AMOUNT_LOWEST, a, b, c));
        assertEquals(List.of(b, a, c), sorted(SortOption.DESCRIPTION_AZ, a, b, c));
        for (SortOption o : SortOption.values()) assertFalse(o.label().isBlank());

        assertTrue(TransactionTypeFilter.ALL.matches(a));
        assertTrue(TransactionTypeFilter.INCOME.matches(a));
        assertFalse(TransactionTypeFilter.INCOME.matches(b));
        assertTrue(TransactionTypeFilter.EXPENSE.matches(b));
        assertFalse(TransactionTypeFilter.EXPENSE.matches(a));
        for (TransactionTypeFilter f : TransactionTypeFilter.values()) assertFalse(f.label().isBlank());
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
    }

    private static List<Transaction> sorted(SortOption option, Transaction... items) {
        return Arrays.stream(items).sorted(option.comparator()).toList();
    }
}