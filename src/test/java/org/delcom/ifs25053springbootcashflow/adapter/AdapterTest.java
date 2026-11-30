package org.delcom.ifs25053springbootcashflow.adapter;

import org.delcom.ifs25053springbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.ifs25053springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25053springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25053springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25053springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25053springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AdapterTest {
    @TempDir Path tmp;

    @Test
    void presenter() {
        FinancePresenter p = new FinancePresenter();
        assertEquals("Rp 1,000,000.00", p.formatMoney(1_000_000));
        assertEquals("-Rp 500.00", p.formatMoney(-500));
        Transaction t = new Transaction(1, 1, "Gaji", 1_000_000, TransactionType.INCOME, null, LocalDateTime.now());
        assertEquals("[1] Gaji | Rp 1,000,000.00 | [Pemasukan]", p.formatTransaction(t));
        assertEquals("Saldo: Rp 4,975,000.00", p.formatBalance(4_975_000));
        assertFalse(p.formatDate(LocalDateTime.of(2026, 11, 30, 8, 21)).isBlank());
    }

    @Test
    void fileStorage() throws Exception {
        FileStorage fs = new FileStorage(tmp.resolve("up").toString());
        assertTrue(fs.locationUri().startsWith("file:"));
        assertTrue(fs.locationUri().endsWith("/"));
        String name = fs.store("foto.PNG", new ByteArrayInputStream(new byte[]{1, 2, 3}));
        assertTrue(name.endsWith(".png"));
        assertTrue(Files.exists(fs.root().resolve(name)));
        assertTrue(fs.locationUri().endsWith("/"));

        assertThrows(ValidationException.class, () -> fs.store("a.exe", new ByteArrayInputStream(new byte[0])));
        assertThrows(ValidationException.class, () -> fs.store("noext", new ByteArrayInputStream(new byte[0])));
        assertThrows(ValidationException.class, () -> fs.store(null, new ByteArrayInputStream(new byte[0])));

        Path file = Files.createFile(tmp.resolve("afile"));
        FileStorage broken = new FileStorage(file.toString());
        assertThrows(DomainException.class, () -> broken.store("a.png", new ByteArrayInputStream(new byte[0])));
    }

    @Test
    void inMemoryAi() throws Exception {
        List<AiGeneratedTransaction> r = new InMemoryFinanceAiService().generateTransactions("test");
        assertEquals(2, r.size());
        assertEquals(TransactionType.INCOME, r.get(0).type());
        assertThrows(DomainException.class, () -> new InMemoryFinanceAiService(true).generateTransactions("x"));
    }
}