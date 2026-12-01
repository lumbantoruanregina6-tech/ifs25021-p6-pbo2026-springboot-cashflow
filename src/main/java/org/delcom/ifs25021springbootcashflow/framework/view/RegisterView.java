package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.usecase.AuthUseCase;

/** Form pendaftaran akun baru. */
@Route("register")
@PageTitle("Daftar | Cashflow")
public class RegisterView extends VerticalLayout {

    private static final String FIELD_WIDTH = "320px";

    public RegisterView(AuthUseCase auth) {
        setSizeFull();
        getElement().setAttribute("role", "main");
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        TextField fullName = new TextField("Nama lengkap");
        fullName.setWidth(FIELD_WIDTH);

        TextField username = new TextField("Username");
        username.setWidth(FIELD_WIDTH);

        PasswordField password = new PasswordField("Password");
        password.setWidth(FIELD_WIDTH);

        PasswordField confirm = new PasswordField("Konfirmasi Password");
        confirm.setWidth(FIELD_WIDTH);

        Button submit = new Button("Daftar", e -> {
            if (!password.getValue().equals(confirm.getValue())) {
                Toast.error("Password tidak sama");
                return;
            }
            try {
                auth.register(username.getValue(), password.getValue(), fullName.getValue());
                Toast.success("Akun dibuat, silakan masuk");
                UI.getCurrent().navigate(LoginView.class);
            } catch (DomainException ex) {
                Toast.error(ex.getMessage());
            }
        });
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidth(FIELD_WIDTH);

        add(new H1("Daftar"), fullName, username, password, confirm, submit,
                new RouterLink("Sudah punya akun? Masuk", LoginView.class));
    }
}