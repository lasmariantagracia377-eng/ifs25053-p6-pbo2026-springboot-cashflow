package org.delcom.ifs25053springbootcashflow.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25053springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25053springbootcashflow.domain.entity.User;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25053springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25053springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25053springbootcashflow.usecase.UserUseCase;

@Route(value = "user-transactions", layout = MainLayout.class)
@PageTitle("Transaksi Pengguna | Cashflow")
public class UserTransactionsView extends VerticalLayout implements HasUrlParameter<Integer>, BeforeEnterObserver {
    private final IUserRepository users;
    private final UserUseCase userUseCase;
    private final FinanceUseCase finance;
    private final FinancePresenter presenter;
    private final H3 title = new H3("Transaksi Pengguna");
    private final Span balance = new Span();
    private final TransactionGrid grid;
    private Integer targetId;

    public UserTransactionsView(IUserRepository users, UserUseCase userUseCase,
                                FinanceUseCase finance, FinancePresenter presenter) {
        this.users = users;
        this.userUseCase = userUseCase;
        this.finance = finance;
        this.presenter = presenter;
        this.grid = new TransactionGrid(presenter, null); // read-only
        getElement().setAttribute("role", "main");
        setSizeFull();
        add(title, balance, grid);
        expand(grid);
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Integer parameter) {
        this.targetId = parameter;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User me = AuthSession.currentUser(users);
        if (me == null) event.forwardTo(LoginView.class);
        else if (!me.isAdmin()) event.forwardTo(FinanceView.class);
        else if (targetId == null) event.forwardTo(UsersView.class);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        if (targetId == null) return;
        try {
            User target = userUseCase.getUser(targetId);
            title.setText("Transaksi: " + target.fullName() + " (" + target.username() + ")");
            balance.setText(presenter.formatBalance(finance.getBalance(targetId)));
            grid.setItems(finance.listTransactions(targetId));
        } catch (DomainException ex) {
            Notify.error(ex.getMessage());
            UI.getCurrent().navigate(UsersView.class);
        }
    }
}