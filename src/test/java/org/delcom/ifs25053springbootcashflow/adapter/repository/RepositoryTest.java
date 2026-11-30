package org.delcom.ifs25053springbootcashflow.adapter.repository;

import org.delcom.ifs25053springbootcashflow.TestDb;
import org.delcom.ifs25053springbootcashflow.domain.entity.*;
import org.delcom.ifs25053springbootcashflow.domain.repository.ITransactionRepository;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;
import org.junit.jupiter.api.Test;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class RepositoryTest {

    @Test
    void inMemory() {
        exercise(new UserRepository(), new TransactionRepository());
    }

    @Test
    void jdbc() {
        DataSource ds = TestDb.create();
        exercise(new JdbcUserRepository(ds), new JdbcTransactionRepository(ds));
    }

    @Test
    void inMemorySequenceFollowsExplicitIds() {
        UserRepository repo = new UserRepository();
        repo.save(new User(50, "x", "h", "X", Role.USER, null));
        assertEquals(51, repo.create("y", "h", "Y", Role.USER).id());
    }

    private void exercise(IUserRepository users, ITransactionRepository txs) {
        User u = users.create("alice", "hash", "Alice", Role.USER);
        assertTrue(u.id() > 0);
        assertEquals("alice", users.findByUsername("alice").orElseThrow().username());
        assertTrue(users.findByUsername("zzz").isEmpty());

        users.save(u.withProfile("Alice B", "h2").withPhoto("a.png"));
        User got = users.findById(u.id()).orElseThrow();
        assertEquals(u.id(), got.id());
        assertEquals("alice", got.username());
        assertEquals("Alice B", got.fullName());
        assertEquals("h2", got.passwordHash());
        assertEquals("a.png", got.photoPath());
        assertEquals(Role.USER, got.role());

        User bob = users.save(new User(0, "bob", "h", "Bob", Role.ADMIN, "b.png"));
        assertTrue(bob.id() > u.id());
        assertEquals("b.png", users.findById(bob.id()).orElseThrow().photoPath());
        assertEquals(2, users.findAll().size());
        assertEquals(1, users.findBy(User::isAdmin).size());
        assertTrue(users.findById(999).isEmpty());

        Transaction t1 = txs.create(u.id(), "Gaji", 5_000_000, TransactionType.INCOME, null);
        Transaction t2 = txs.create(u.id(), "Makan", 25_000, TransactionType.EXPENSE, "p.png");
        assertEquals(2, txs.findByUserId(u.id()).size());
        assertEquals(0, txs.findByUserId(bob.id()).size());
        assertEquals(t2.id(), txs.findByUserId(u.id()).get(0).id());

        Transaction g = txs.findById(t2.id()).orElseThrow();
        assertEquals(t2.id(), g.id());
        assertEquals(u.id(), g.userId());
        assertEquals("Makan", g.description());
        assertEquals(25_000, g.amount());
        assertEquals(TransactionType.EXPENSE, g.type());
        assertEquals("p.png", g.proofPath());
        assertNotNull(g.createdAt());
        assertTrue(txs.findById(999).isEmpty());

        txs.save(new Transaction(t1.id(), u.id(), "Gaji Baru", 6_000_000, TransactionType.INCOME, "x.png", t1.createdAt()));
        assertEquals("Gaji Baru", txs.findById(t1.id()).orElseThrow().description());
        assertEquals(6_000_000, txs.findById(t1.id()).orElseThrow().amount());

        Transaction fresh = txs.save(new Transaction(0, u.id(), "Baru", 10, TransactionType.EXPENSE, null, LocalDateTime.now()));
        assertTrue(fresh.id() > 0);
        assertEquals(3, txs.findAll().size());
        assertEquals(1, txs.findBy(Transaction::isIncome).size());

        assertTrue(txs.deleteById(t1.id()));
        assertFalse(txs.deleteById(t1.id()));
        assertTrue(txs.findById(t1.id()).isEmpty());
        assertTrue(txs.deleteById(t2.id()));
        assertTrue(txs.deleteById(fresh.id()));
        assertTrue(users.deleteById(bob.id()));
        assertFalse(users.deleteById(bob.id()));
    }
}