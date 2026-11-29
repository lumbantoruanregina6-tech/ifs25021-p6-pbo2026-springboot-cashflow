package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25021springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25021springbootcashflow.usecase.UserUseCase;

import java.util.Map;

/** Daftar pengguna (khusus ADMIN). */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | Cashflow")
public class UsersView extends VerticalLayout implements BeforeEnterObserver {
    private final IUserRepository users;
    private final UserUseCase userUseCase;
    private final Grid<User> grid = new Grid<>(User.class, false);

    public UsersView(IUserRepository users, UserUseCase userUseCase) {
        this.users = users;
        this.userUseCase = userUseCase;
        setSizeFull();
        grid.addColumn(User::getId).setHeader("ID").setSortable(true).setFlexGrow(0).setWidth("90px");
        grid.addColumn(User::getUsername).setHeader("Username").setSortable(true);
        grid.addColumn(User::getFullName).setHeader("Nama").setSortable(true).setFlexGrow(2);
        grid.addColumn(u -> u.getRole().name()).setHeader("Role").setSortable(true);
        grid.addComponentColumn(u -> {
            Button open = new Button("Lihat Transaksi", e -> UI.getCurrent().navigate("user-transactions",
                    QueryParameters.simple(Map.of("userId", String.valueOf(u.getId())))));
            open.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            return open;
        }).setHeader("Aksi");
        GridStyles.apply(grid);
        add(new PageCard("Daftar Pengguna", grid));
        expand(grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User me = AuthSession.currentUser(users);
        if (me == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        if (!me.isAdmin()) {
            event.forwardTo(FinanceView.class);
            return;
        }
        try {
            grid.setItems(userUseCase.listUsers());
        } catch (DomainException e) {
            Toast.error(e.getMessage());
        }
    }
}
