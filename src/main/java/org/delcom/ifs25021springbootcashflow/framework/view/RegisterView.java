package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("register")
@PageTitle("Register")
public class RegisterView extends VerticalLayout {

    private static final String FIELD_WIDTH = "320px";

    public RegisterView() {
        setSizeFull();
        getElement().setAttribute("role", "main");
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        TextField username = new TextField("Username");
        username.setWidth(FIELD_WIDTH);
        username.setRequired(true);

        PasswordField password = new PasswordField("Password");
        password.setWidth(FIELD_WIDTH);
        password.setRequired(true);

        PasswordField confirm = new PasswordField("Konfirmasi Password");
        confirm.setWidth(FIELD_WIDTH);
        confirm.setRequired(true);

        Button submit = new Button("Daftar", e -> {
            if (!password.getValue().equals(confirm.getValue())) {
                Notification.show("Password tidak sama");
                return;
            }
            Notification.show("Fitur pendaftaran belum diaktifkan");
        });
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidth(FIELD_WIDTH);

        RouterLink loginLink = new RouterLink("Sudah punya akun? Masuk", LoginView.class);

        add(new H1("Register"), username, password, confirm, submit, loginLink);
    }
}