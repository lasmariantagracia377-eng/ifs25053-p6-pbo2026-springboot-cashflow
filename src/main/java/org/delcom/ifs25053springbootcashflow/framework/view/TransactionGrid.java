package org.delcom.ifs25053springbootcashflow.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import org.delcom.ifs25053springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25053springbootcashflow.domain.entity.Transaction;
import java.util.Comparator;
import java.util.function.Consumer;

public class TransactionGrid extends Grid<Transaction> {

    /** onDelete == null berarti tampilan read-only (tanpa kolom tindakan). */
    public TransactionGrid(FinancePresenter presenter, Consumer<Transaction> onDelete) {
        addColumn(Transaction::id).setHeader("ID").setSortable(true).setFlexGrow(0).setWidth("80px");
        addColumn(Transaction::description).setHeader("Keterangan").setSortable(true).setFlexGrow(3);
        addColumn(t -> presenter.formatMoney(t.amount())).setHeader("Jumlah")
                .setComparator(Comparator.comparingLong(Transaction::amount)).setFlexGrow(2);
        addComponentColumn(this::typeBadge).setHeader("Tipe").setFlexGrow(1);
        addComponentColumn(this::proof).setHeader("Bukti").setFlexGrow(1);
        addColumn(t -> presenter.formatDate(t.createdAt())).setHeader("Waktu")
                .setComparator(Comparator.comparing(Transaction::createdAt)).setFlexGrow(2);
        if (onDelete != null) {
            addComponentColumn(t -> {
                Button b = new Button(VaadinIcon.TRASH.create(), e -> onDelete.accept(t));
                b.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
                b.setAriaLabel("Hapus");
                return b;
            }).setHeader("Tindakan").setFlexGrow(0).setWidth("110px");
        }
        GridStyles.apply(this);
    }

    private Component typeBadge(Transaction t) {
        Span badge = new Span(t.type().label());
        badge.getElement().getThemeList().add("badge " + (t.isIncome() ? "success" : "error"));
        return badge;
    }

    private Component proof(Transaction t) {
        if (t.proofPath() == null) return new Span("-");
        String src = "/uploads/" + t.proofPath();
        Image img = new Image(src, "Bukti");
        img.addClassName("thumb");
        img.addClickListener(e -> new ImagePreviewDialog(src).open());
        return img;
    }
}