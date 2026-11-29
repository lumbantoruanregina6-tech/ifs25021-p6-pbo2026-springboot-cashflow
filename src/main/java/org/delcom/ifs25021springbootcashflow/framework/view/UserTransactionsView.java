package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25021springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25021springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25021springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25021springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25021springbootcashflow.usecase.UserUseCase;

/** Transaksi milik satu pengguna (khusus ADMIN, hanya-baca). Query: ?userId=N */
@Route(value = "user-transactions", layout = MainLayout.class)
@PageTitle("Transaksi Pengguna | Cashflow")
public class UserTransactionsView extends VerticalLayout implements BeforeEnterObserver {
    private final IUserRepository users;
    private final UserUseCase userUseCase;
    private final FinanceUseCase finance;
    private final FinancePresenter presenter;
    private final H3 heading = new H3();
    private final Grid<Transaction> grid = new Grid<>(Transaction.class, false);

    public UserTransactionsView(IUserRepository users, UserUseCase userUseCase, FinanceUseCase finance,
                                FinancePresenter presenter) {
        this.users = users;
        this.userUseCase = userUseCase;
        this.finance = finance;
        this.presenter = presenter;
        setSizeFull();
        grid.addColumn(Transaction::getId).setHeader("ID").setSortable(true).setFlexGrow(0).setWidth("90px");
        grid.addColumn(Transaction::getDescription).setHeader("Keterangan").setSortable(true).setFlexGrow(2);
        grid.addColumn(t -> presenter.formatMoney(t.getAmount())).setHeader("Jumlah");
        grid.addColumn(t -> t.getType().label()).setHeader("Tipe");
        grid.addColumn(t -> presenter.formatDate(t.getCreatedAt())).setHeader("Waktu");
        GridStyles.apply(grid);
        Button back = new Button("Kembali", VaadinIcon.ARROW_LEFT.create(),
                e -> getUI().ifPresent(ui -> ui.navigate(UsersView.class)));
        add(back, new PageCard(null, heading, grid));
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
            int id = Integer.parseInt(event.getLocation().getQueryParameters()
                    .getSingleParameter("userId").orElse(""));
            User target = userUseCase.getUser(id);
            heading.setText("Transaksi " + target.getFullName() + " (" + target.getUsername() + ")");
            grid.setItems(finance.listTransactions(id, null, null, null));
            FinanceUseCase.Summary s = finance.getSummary(id);
            heading.setText(heading.getText() + " - " + presenter.formatBalance(s.balance()));
        } catch (NumberFormatException e) {
            Toast.error("Parameter userId tidak valid");
            event.forwardTo(UsersView.class);
        } catch (DomainException e) {
            Toast.error(e.getMessage());
            event.forwardTo(UsersView.class);
        }
    }
}
