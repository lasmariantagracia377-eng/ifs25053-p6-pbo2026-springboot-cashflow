package org.delcom.ifs25053springbootcashflow.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25053springbootcashflow.domain.entity.User;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25053springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25053springbootcashflow.usecase.UserUseCase;

@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | Cashflow")
public class UsersView extends VerticalLayout implements BeforeEnterObserver {
    private final IUserRepository users;
    private final UserUseCase userUseCase;
    private final Grid<User> grid = new Grid<>();

    public UsersView(IUserRepository users, UserUseCase userUseCase) {
        this.users = users;
        this.userUseCase = userUseCase;
        getElement().setAttribute("role", "main");
        setSizeFull();
        grid.addColumn(User::id).setHeader("ID").setSortable(true).setFlexGrow(0).setWidth("80px");
        grid.addColumn(User::username).setHeader("Username").setSortable(true);
        grid.addColumn(User::fullName).setHeader("Nama").setSortable(true);
        grid.addColumn(u -> u.role().name()).setHeader("Role");
        grid.addComponentColumn(u -> new Button("Lihat Transaksi",
                e -> UI.getCurrent().navigate(UserTransactionsView.class, u.id()))).setHeader("Tindakan");
        GridStyles.apply(grid);
        add(new H3("Daftar Pengguna"), grid);
        expand(grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User me = AuthSession.currentUser(users);
        if (me == null) event.forwardTo(LoginView.class);
        else if (!me.isAdmin()) event.forwardTo(FinanceView.class);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        grid.setItems(userUseCase.listUsers());
    }
}