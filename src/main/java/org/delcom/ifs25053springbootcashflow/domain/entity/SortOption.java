package org.delcom.ifs25053springbootcashflow.domain.entity;

import java.util.Comparator;
import java.util.Locale;

public enum SortOption {
    NEWEST_FIRST("Terbaru di atas",
            Comparator.comparing(Transaction::createdAt).thenComparingInt(Transaction::id).reversed()),
    OLDEST_FIRST("Terlama di atas",
            Comparator.comparing(Transaction::createdAt).thenComparingInt(Transaction::id)),
    AMOUNT_HIGHEST("Jumlah terbesar",
            Comparator.comparingLong(Transaction::amount).reversed()),
    AMOUNT_LOWEST("Jumlah terkecil",
            Comparator.comparingLong(Transaction::amount)),
    DESCRIPTION_AZ("Keterangan A-Z",
            Comparator.comparing((Transaction t) -> t.description().toLowerCase(Locale.ROOT)));

    private final String label;
    private final Comparator<Transaction> comparator;

    SortOption(String label, Comparator<Transaction> comparator) {
        this.label = label;
        this.comparator = comparator;
    }

    public String label() { return label; }

    public Comparator<Transaction> comparator() { return comparator; }
}