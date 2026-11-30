package org.delcom.ifs25053springbootcashflow.adapter.presenter;

import org.delcom.ifs25053springbootcashflow.domain.entity.Transaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class FinancePresenter {
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.of("id", "ID"));

    public String formatMoney(long amount) {
        String text = String.format(Locale.US, "Rp %,.2f", BigDecimal.valueOf(amount).abs());
        return amount < 0 ? "-" + text : text;
    }

    public String formatTransaction(Transaction t) {
        return "[%d] %s | %s | [%s]".formatted(t.id(), t.description(), formatMoney(t.amount()), t.type().label());
    }

    public String formatBalance(long balance) { return "Saldo: " + formatMoney(balance); }

    public String formatDate(LocalDateTime time) { return DATE.format(time); }
}