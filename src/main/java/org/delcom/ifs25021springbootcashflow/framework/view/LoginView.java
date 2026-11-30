package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25021springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25021springbootcashflow.usecase.AuthUseCase;

/** Form login. Elemen native: login-username, login-password, login-submit. */
@Route("login")
@PageTitle("Masuk | Cashflow")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {
    private static final String FONT_SIZE = "font-size";
    private static final String ARIA_LABEL = "aria-label";
    private final AuthUseCase auth;
    private final IUserRepository users;
    private final Input username = new Input();
    private final Input password = new Input();
    private final NativeButton submit = new NativeButton("Masuk");

    public LoginView(AuthUseCase auth, IUserRepository users) {
        this.auth = auth;
        this.users = users;
        setSizeFull();
        getElement().setAttribute("role", "main"); // landmark utama untuk aksesibilitas
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        username.setId("login-username");
        username.setType("text");
        username.setPlaceholder("Username");
        username.getElement().setAttribute(ARIA_LABEL, "Username");
        password.setId("login-password");
        password.setType("password");
        password.setPlaceholder("Password");
        password.getElement().setAttribute(ARIA_LABEL, "Password");
        for (Input in : new Input[]{username, password}) {
            in.setValueChangeMode(ValueChangeMode.EAGER);
            in.getStyle().set("width", "100%").set("padding", "10px 12px").set("box-sizing", "border-box")
                    .set("border", "1px solid var(--lumo-contrast-30pct)")
                    .set("border-radius", "var(--lumo-border-radius-m)").set(FONT_SIZE, "1rem");
        }
        submit.setId("login-submit");
        submit.getStyle().set("width", "100%").set("padding", "10px 12px").set("cursor", "pointer")
                .set("border", "none").set("border-radius", "var(--lumo-border-radius-m)")
                .set("background", "#2563EB").set("color", "#fff").set(FONT_SIZE, "1rem");
        submit.addClickListener(e -> doLogin());
        submit.addClickShortcut(Key.ENTER);

        H1 title = new H1("Masuk ke Cashflow");
        title.getStyle().set("margin", "0").set(FONT_SIZE, "var(--lumo-font-size-xl)");
        VerticalLayout form = new VerticalLayout(title, new Paragraph("Catat pemasukan dan pengeluaranmu."),
                username, password, submit,
                new Span(new Span("Belum punya akun? "), new RouterLink("Daftar", RegisterView.class)));
        form.setWidth("360px");
        form.setMaxWidth("100%");
        form.setSpacing(true);
        add(new PageCard(null, form));
    }

    private void doLogin() {
        try {
            User user = auth.login(username.getValue(), password.getValue());
            AuthSession.login(user);
            UI.getCurrent().navigate(FinanceView.class);
        } catch (DomainException e) {
            Toast.error(e.getMessage());
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(users) != null) event.forwardTo(FinanceView.class);
    }
}