package org.delcom.ifs25053springbootcashflow.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25053springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25053springbootcashflow.usecase.AuthUseCase;

@Route("register")
@PageTitle("Daftar | Cashflow")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthUseCase auth;
    private final IUserRepository users;
    private final TextField fullName = new TextField("Nama lengkap");
    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final PasswordField confirm = new PasswordField("Ulangi password");
    private final ProgressBar progress = new ProgressBar();
    private final Button registerButton = new Button("Daftar");

    public RegisterView(AuthUseCase auth, IUserRepository users) {
        this.auth = auth;
        this.users = users;
        getElement().setAttribute("role", "main");
        setSizeFull();
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        fullName.setWidthFull();
        username.setWidthFull();
        password.setWidthFull();
        confirm.setWidthFull();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        registerButton.setWidthFull();
        registerButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        registerButton.addClickListener(e -> submit());

        H1 heading = new H1("Daftar Akun");
        heading.getStyle().set("font-size", "var(--lumo-font-size-xxl)");
        heading.getStyle().set("margin", "0");

        PageCard card = new PageCard(heading, fullName, username, password, confirm, progress,
                registerButton, new RouterLink("Sudah punya akun? Masuk", LoginView.class));
        card.addClassName("auth-card");
        add(card);
    }

    private void submit() {
        progress.setVisible(true);
        registerButton.setEnabled(false);
        try {
            if (!password.getValue().equals(confirm.getValue())) {
                throw new ValidationException("Konfirmasi password tidak sama");
            }
            auth.register(username.getValue(), password.getValue(), fullName.getValue());
            Notify.success("Registrasi berhasil, silakan login");
            UI.getCurrent().navigate(LoginView.class);
        } catch (DomainException ex) {
            Notify.error(ex.getMessage());
        } finally {
            progress.setVisible(false);
            registerButton.setEnabled(true);
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users) != null) event.forwardTo(FinanceView.class);
    }
}