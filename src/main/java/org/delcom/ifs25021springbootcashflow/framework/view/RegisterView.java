package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25021springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25021springbootcashflow.usecase.AuthUseCase;

/** Form registrasi user baru (role USER). */
@Route("register")
@PageTitle("Daftar | Cashflow")
public class RegisterView extends VerticalLayout implements BeforeEnterObserver {
    private final AuthUseCase auth;
    private final IUserRepository users;
    private final TextField fullName = new TextField("Nama lengkap");
    private final TextField username = new TextField("Username");
    private final PasswordField password = new PasswordField("Password");
    private final PasswordField confirm = new PasswordField("Ulangi password");

    public RegisterView(AuthUseCase auth, IUserRepository users) {
        this.auth = auth;
        this.users = users;
        setSizeFull();
        getElement().setAttribute("role", "main"); // landmark utama untuk aksesibilitas
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        Button submit = new Button("Daftar", e -> doRegister());
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        for (var f : new com.vaadin.flow.component.textfield.TextFieldBase<?, ?>[]{fullName, username, password, confirm}) {
            f.setWidthFull();
        }
        H1 title = new H1("Buat akun baru");
        title.getStyle().set("margin", "0").set("font-size", "var(--lumo-font-size-xl)");
        VerticalLayout form = new VerticalLayout(title, fullName, username, password, confirm, submit,
                new Span(new Span("Sudah punya akun? "), new RouterLink("Masuk", LoginView.class)));
        form.setWidth("380px");
        form.setMaxWidth("100%");
        add(new PageCard(null, form));
    }

    private void doRegister() {
        if (!password.getValue().equals(confirm.getValue())) {
            Toast.error("Konfirmasi password tidak sama");
            return;
        }
        try {
            auth.register(username.getValue(), password.getValue(), fullName.getValue());
            Toast.success("Registrasi berhasil, silakan masuk");
            UI.getCurrent().navigate(LoginView.class);
        } catch (DomainException e) {
            Toast.error(e.getMessage());
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users) != null) event.forwardTo(FinanceView.class);
    }
}