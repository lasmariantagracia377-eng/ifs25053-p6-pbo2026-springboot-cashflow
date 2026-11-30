package org.delcom.ifs25053springbootcashflow.framework.view;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25053springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25053springbootcashflow.domain.entity.User;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25053springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25053springbootcashflow.usecase.UserUseCase;
import java.io.ByteArrayInputStream;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | Cashflow")
public class ProfileView extends VerticalLayout {
    private final IUserRepository users;
    private final UserUseCase userUseCase;
    private final FileStorage storage;
    private final TextField username = new TextField("Username");
    private final TextField fullName = new TextField("Nama lengkap");
    private final PasswordField password = new PasswordField("Password baru (kosongkan jika tidak diubah)");
    private final ImageUpload photo = new ImageUpload("Unggah foto profil");
    private final ProgressBar progress = new ProgressBar();
    private final Button save = new Button("Simpan Profil");

    public ProfileView(IUserRepository users, UserUseCase userUseCase, FileStorage storage) {
        this.users = users;
        this.userUseCase = userUseCase;
        this.storage = storage;
        getElement().setAttribute("role", "main");
        username.setReadOnly(true);
        username.setWidthFull();
        fullName.setWidthFull();
        password.setWidthFull();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> submit());

        PageCard card = new PageCard(new H3("Pengaturan Profil"), username, fullName, password, photo, progress, save);
        card.addClassName("profile-card");
        add(card);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        User me = AuthSession.currentUser(users);
        if (me != null) {
            username.setValue(me.username());
            fullName.setValue(me.fullName());
        }
    }

    private void submit() {
        progress.setVisible(true);
        save.setEnabled(false);
        try {
            User me = AuthSession.requireUser(users);
            if (photo.hasFile()) {
                String path = storage.store(photo.fileName(), new ByteArrayInputStream(photo.data()));
                userUseCase.updatePhoto(me.id(), path);
            }
            User updated = userUseCase.updateProfile(me.id(), fullName.getValue(), password.getValue());
            AuthSession.login(updated);
            Notify.success("Profil berhasil diperbarui");
            UI.getCurrent().getPage().reload();
        } catch (DomainException ex) {
            Notify.error(ex.getMessage());
        } finally {
            progress.setVisible(false);
            save.setEnabled(true);
        }
    }
}