package org.delcom.ifs25053springbootcashflow.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25053springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25053springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25053springbootcashflow.domain.entity.*;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25053springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25053springbootcashflow.usecase.FinanceAiUseCase;
import org.delcom.ifs25053springbootcashflow.usecase.FinanceUseCase;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Catatan Keuangan | Cashflow")
public class FinanceView extends VerticalLayout {
    private final FinanceUseCase finance;
    private final FinanceAiUseCase ai;
    private final FinancePresenter presenter;
    private final FileStorage storage;
    private final IUserRepository users;

    private final Span totalValue = new Span("0");
    private final Span incomeValue = new Span();
    private final Span expenseValue = new Span();
    private final Span balanceValue = new Span();
    private final TextField search = new TextField();
    private final ComboBox<TransactionTypeFilter> filter = new ComboBox<>();
    private final ComboBox<SortOption> sort = new ComboBox<>();
    private final TransactionGrid grid;

    public FinanceView(FinanceUseCase finance, FinanceAiUseCase ai, FinancePresenter presenter,
                       FileStorage storage, IUserRepository users) {
        this.finance = finance;
        this.ai = ai;
        this.presenter = presenter;
        this.storage = storage;
        this.users = users;
        this.grid = new TransactionGrid(presenter, this::confirmDelete);
        getElement().setAttribute("role", "main");
        setSizeFull();

        Div cards = new Div(
                new StatCard("Total Transaksi", totalValue, null),
                new StatCard("Total Pemasukan", incomeValue, "stat-income"),
                new StatCard("Total Pengeluaran", expenseValue, "stat-expense"),
                new StatCard("Saldo", balanceValue, null));
        cards.addClassName("stat-grid");

        search.setPlaceholder("Cari keterangan...");
        search.setAriaLabel("Cari keterangan");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());

        filter.setLabel("Tipe");
        filter.setItems(TransactionTypeFilter.values());
        filter.setItemLabelGenerator(TransactionTypeFilter::label);
        filter.setValue(TransactionTypeFilter.ALL);
        filter.setAllowCustomValue(false);
        filter.addValueChangeListener(e -> refresh());

        sort.setLabel("Urutkan");
        sort.setItems(SortOption.values());
        sort.setItemLabelGenerator(SortOption::label);
        sort.setValue(SortOption.NEWEST_FIRST);
        sort.setAllowCustomValue(false);
        sort.addValueChangeListener(e -> refresh());

        Button reload = new Button("Muat Ulang", VaadinIcon.REFRESH.create(), e -> refresh());
        Button aiButton = new Button("Generate AI", VaadinIcon.MAGIC.create(), e -> openAi());
        Button income = new Button("Tambah Pemasukan", VaadinIcon.PLUS.create(),
                e -> openForm(TransactionType.INCOME));
        income.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_PRIMARY);
        Button expense = new Button("Tambah Pengeluaran", VaadinIcon.MINUS.create(),
                e -> openForm(TransactionType.EXPENSE));
        expense.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(search, filter, sort, reload, aiButton, income, expense);
        toolbar.setWidthFull();
        toolbar.setDefaultVerticalComponentAlignment(Alignment.END);
        toolbar.getStyle().set("flex-wrap", "wrap");

        add(cards, toolbar, grid);
        expand(grid);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        refresh();
    }

    private void refresh() {
        User me = AuthSession.currentUser(users);
        if (me == null) return;
        try {
            grid.setItems(finance.listTransactions(me.id(), search.getValue(), filter.getValue(), sort.getValue()));
            FinanceUseCase.Summary s = finance.getSummary(me.id());
            totalValue.setText(String.valueOf(s.count()));
            incomeValue.setText(presenter.formatMoney(s.income()));
            expenseValue.setText(presenter.formatMoney(s.expense()));
            balanceValue.setText(presenter.formatMoney(s.balance()));
        } catch (DomainException ex) {
            Notify.error(ex.getMessage());
        }
    }

    private void openForm(TransactionType type) {
        AppDialog dialog = new AppDialog("Tambah " + type.label());
        TextField description = new TextField("Keterangan");
        description.setWidthFull();
        TextField amount = new TextField("Jumlah (Rp)");
        amount.setAllowedCharPattern("[0-9]");
        amount.setWidthFull();
        ImageUpload proof = new ImageUpload("Unggah bukti (opsional)");
        dialog.addContent(description, amount, proof);

        Button cancel = new Button("Batal", e -> dialog.close());
        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            dialog.progress().setVisible(true);
            save.setEnabled(false);
            try {
                User me = AuthSession.requireUser(users);
                String path = proof.hasFile()
                        ? storage.store(proof.fileName(), new ByteArrayInputStream(proof.data()))
                        : null;
                Transaction t = finance.addTransaction(me.id(), description.getValue(),
                        finance.parseAmount(amount.getValue()), type, path);
                Notify.success("Tersimpan: " + presenter.formatTransaction(t));
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            } finally {
                dialog.progress().setVisible(false);
                save.setEnabled(true);
            }
        });
        dialog.addActions(cancel, save);
        dialog.open();
    }

    private void confirmDelete(Transaction t) {
        AppDialog dialog = new AppDialog("Hapus Transaksi");
        dialog.addContent(new Span("Hapus transaksi " + presenter.formatTransaction(t) + " ?"));
        Button cancel = new Button("Batal", e -> dialog.close());
        Button delete = new Button("Hapus");
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        delete.addClickListener(e -> {
            try {
                finance.deleteTransaction(AuthSession.requireUser(users).id(), t.id());
                Notify.success("Transaksi dihapus");
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            }
        });
        dialog.addActions(cancel, delete);
        dialog.open();
    }

    private void openAi() {
        AppDialog dialog = new AppDialog("Generate AI");
        dialog.setWidth("680px");
        TextArea prompt = new TextArea("Catatan keuangan");
        prompt.setPlaceholder("Contoh: gaji masuk 5 juta, bayar kos 1,5 juta, makan siang 25 ribu");
        prompt.setWidthFull();
        prompt.setMinHeight("120px");

        Grid<AiGeneratedTransaction> preview = new Grid<>();
        preview.addColumn(AiGeneratedTransaction::description).setHeader("Keterangan").setFlexGrow(3);
        preview.addColumn(i -> presenter.formatMoney(i.amount())).setHeader("Jumlah").setFlexGrow(2);
        preview.addColumn(i -> i.type().label()).setHeader("Tipe").setFlexGrow(1);
        preview.setHeight("220px");
        preview.setVisible(false);
        dialog.addContent(prompt, preview);

        List<AiGeneratedTransaction> result = new ArrayList<>();
        Button cancel = new Button("Batal", e -> dialog.close());
        Button process = new Button("Proses AI");
        Button add = new Button("Tambahkan ke Catatan");
        add.setEnabled(false);
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        process.addClickListener(e -> {
            String text = prompt.getValue();
            UI ui = UI.getCurrent();
            dialog.progress().setVisible(true);
            process.setEnabled(false);
            add.setEnabled(false);
            CompletableFuture.supplyAsync(() -> {
                try {
                    return ai.generateTransactions(text);
                } catch (DomainException ex) {
                    throw new CompletionException(ex);
                }
            }).whenComplete((items, err) -> ui.access(() -> {
                dialog.progress().setVisible(false);
                process.setEnabled(true);
                if (err != null) {
                    Notify.error(err.getCause() != null ? err.getCause().getMessage() : err.getMessage());
                    return;
                }
                result.clear();
                result.addAll(items);
                preview.setItems(items);
                preview.setVisible(true);
                add.setEnabled(!items.isEmpty());
            }));
        });

        add.addClickListener(e -> {
            try {
                List<Transaction> saved = ai.saveGeneratedTransactions(AuthSession.requireUser(users).id(), result);
                Notify.success(saved.size() + " transaksi ditambahkan");
                dialog.close();
                refresh();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            }
        });
        dialog.addActions(cancel, process, add);
        dialog.open();
    }
}