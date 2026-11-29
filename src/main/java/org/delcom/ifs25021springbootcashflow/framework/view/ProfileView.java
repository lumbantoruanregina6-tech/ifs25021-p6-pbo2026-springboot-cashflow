package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25021springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25021springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25021springbootcashflow.usecase.UserUseCase;

/** Ubah nama, password, dan foto profil. */
@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | Cashflow")
public class ProfileView extends VerticalLayout {
    public ProfileView(IUserRepository users, UserUseCase userUseCase, FileStorage storage) {
        User user = AuthSession.currentUser(users);
        if (user == null) return;
        setWidthFull();
        setMaxWidth("560px");

        Avatar avatar = new Avatar(user.getFullName());
        avatar.setHeight("96px");
        avatar.setWidth("96px");
        if (user.getPhotoPath() != null && !user.getPhotoPath().isBlank()) {
            avatar.setImage(storage.urlOf(user.getPhotoPath()));
        }
        TextField username = new TextField("Username");
        username.setValue(user.getUsername());
        username.setReadOnly(true);
        username.setWidthFull();
        TextField fullName = new TextField("Nama lengkap");
        fullName.setValue(user.getFullName());
        fullName.setWidthFull();
        PasswordField password = new PasswordField("Password baru (kosongkan bila tidak diubah)");
        password.setWidthFull();
        UploadField photo = new UploadField();
        Span photoLabel = new Span("Foto profil baru (opsional)");

        Button save = new Button("Simpan Perubahan", e -> {
            String stored = null;
            try {
                if (photo.hasFile()) stored = storage.store(photo.fileName(), photo.data());
                userUseCase.updateProfile(user.getId(), fullName.getValue(), password.getValue());
                if (stored != null) userUseCase.updatePhoto(user.getId(), stored);
                Toast.success("Profil diperbarui");
                UI.getCurrent().getPage().reload();
            } catch (DomainException ex) {
                if (stored != null) storage.delete(stored);
                Toast.error(ex.getMessage());
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(new PageCard("Profil Saya", avatar, username, fullName, password, photoLabel, photo.component(), save));
    }
}
