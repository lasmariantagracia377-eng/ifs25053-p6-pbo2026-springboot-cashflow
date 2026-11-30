package org.delcom.ifs25053springbootcashflow.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import org.delcom.ifs25053springbootcashflow.domain.entity.User;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25053springbootcashflow.framework.auth.AuthSession;

public class MainLayout extends AppLayout implements BeforeEnterObserver {
    private final IUserRepository users;
    private boolean built;

    public MainLayout(IUserRepository users) {
        this.users = users;
        setPrimarySection(Section.DRAWER);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User me = AuthSession.currentUser(users);
        if (me == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        if (!built) {
            build(me);
            built = true;
        }
    }

    private void build(User me) {
        H1 appTitle = new H1("Cashflow");
        appTitle.addClassName("app-title");

        SideNav nav = new SideNav();
        nav.getElement().setAttribute("role", "navigation");
        nav.getElement().setAttribute("aria-label", "Menu utama");
        nav.addItem(new SideNavItem("Catatan Keuangan", FinanceView.class, VaadinIcon.WALLET.create()));
        nav.addItem(new SideNavItem("Profil", ProfileView.class, VaadinIcon.USER.create()));
        if (me.isAdmin()) {
            nav.addItem(new SideNavItem("Pengguna", UsersView.class, VaadinIcon.USERS.create()));
        }
        addToDrawer(nav);

        Avatar avatar = new Avatar(me.fullName());
        if (me.photoPath() != null) avatar.setImage("/uploads/" + me.photoPath());
        MenuBar menu = new MenuBar();
        menu.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE);
        MenuItem root = menu.addItem(avatar);
        root.getSubMenu().addItem("Profil", e -> UI.getCurrent().navigate(ProfileView.class));
        root.getSubMenu().addItem("Keluar", e -> {
            AuthSession.logout();
            UI.getCurrent().getPage().setLocation("/login");
        });

        Span name = new Span(me.fullName());
        HorizontalLayout bar = new HorizontalLayout(new DrawerToggle(), appTitle, name, menu);
        bar.getElement().setAttribute("role", "banner");
        bar.setWidthFull();
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        bar.expand(appTitle);
        addToNavbar(bar);
    }
}