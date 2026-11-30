package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import org.delcom.ifs25021springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25021springbootcashflow.framework.auth.AuthSession;

/** Layout aplikasi: sidebar, menu avatar (Profil / Keluar), dan guard login global. */
public class MainLayout extends AppLayout implements BeforeEnterObserver {
    private static final String ATTR_ROLE = "role";

    private final IUserRepository users;
    private final FileStorage storage;
    private boolean built;

    public MainLayout(IUserRepository users, FileStorage storage) {
        this.users = users;
        this.storage = storage;
    }

    /** Menandai konten halaman sebagai landmark utama (main) untuk aksesibilitas. */
    @Override
    public void showRouterLayoutContent(HasElement content) {
        super.showRouterLayoutContent(content);
        if (content != null) {
            content.getElement().setAttribute(ATTR_ROLE, "main");
        }
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.currentUser(users);
        if (user == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        if (!built) {
            build(user);
            built = true;
        }
    }

    private void build(User user) {
        H1 title = new H1("Cashflow");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)").set("margin", "0");

        Avatar avatar = new Avatar(user.getFullName());
        if (user.getPhotoPath() != null && !user.getPhotoPath().isBlank()) {
            avatar.setImage(storage.urlOf(user.getPhotoPath()));
        }
        MenuBar menu = new MenuBar();
        menu.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE);
        var root = menu.addItem(avatar);
        root.getSubMenu().addItem("Profil", e -> UI.getCurrent().navigate(ProfileView.class));
        root.getSubMenu().addItem("Keluar", e -> {
            AuthSession.logout();
            UI.getCurrent().navigate(LoginView.class);
        });

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), title, menu);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.expand(title);
        header.getStyle().set("padding", "0 var(--lumo-space-m)");
        header.getElement().setAttribute(ATTR_ROLE, "banner");
        addToNavbar(header);

        SideNav nav = new SideNav();
        nav.getElement().setAttribute(ATTR_ROLE, "navigation");
        nav.getElement().setAttribute("aria-label", "Menu utama");
        nav.addItem(new SideNavItem("Transaksi", FinanceView.class, VaadinIcon.WALLET.create()));
        nav.addItem(new SideNavItem("Profil", ProfileView.class, VaadinIcon.USER.create()));
        if (user.isAdmin()) {
            nav.addItem(new SideNavItem("Pengguna", UsersView.class, VaadinIcon.USERS.create()));
        }
        addToDrawer(nav);
    }
}