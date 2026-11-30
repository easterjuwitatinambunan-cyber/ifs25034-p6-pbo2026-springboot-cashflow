package org.delcom.ifs25034springbootcashflow.framework.view;

import org.delcom.ifs25034springbootcashflow.domain.entity.Role;
import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25034springbootcashflow.framework.auth.AuthSession;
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

/** Layout utama: sidebar + menu avatar (Profil / Keluar) + pengecekan login global. */
public class MainLayout extends AppLayout implements BeforeEnterObserver {

    private final IUserRepository userRepository;
    private boolean built;

    public MainLayout(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.currentUser(userRepository);
        if (user == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        if (!built) {
            built = true;
            build(user);
        }
    }

    private void build(User user) {
        DrawerToggle toggle = new DrawerToggle();
        toggle.getElement().setAttribute("aria-label", "Buka atau tutup menu navigasi");
        H1 title = new H1("Cashflow");
        title.addClassName("app-title");

        HorizontalLayout header = new HorizontalLayout(toggle, title, buildAvatarMenu(user));
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.expand(title);
        header.addClassName("app-header");
        header.addClassName("app-header");
        header.getElement().setAttribute("role", "banner");
        addToNavbar(header);

        SideNav nav = new SideNav();
        nav.setLabel("Menu utama");
        nav.addItem(new SideNavItem("Cashflow", "", VaadinIcon.WALLET.create()));
        nav.addItem(new SideNavItem("Profil", "profile", VaadinIcon.USER.create()));
        if (user.getRole() == Role.ADMIN) {
            nav.addItem(new SideNavItem("Pengguna", "users", VaadinIcon.USERS.create()));
            nav.addItem(new SideNavItem("Transaksi Pengguna", "user-transactions", VaadinIcon.LIST.create()));
        }
        addToDrawer(nav);
    }

    private MenuBar buildAvatarMenu(User user) {
        Avatar avatar = new Avatar(user.getFullName());
        if (user.getPhotoPath() != null) {
            avatar.setImage("/uploads/" + user.getPhotoPath());
        }
        MenuBar menu = new MenuBar();
        menu.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE);
        var root = menu.addItem(avatar);
        root.getElement().setAttribute("aria-label", "Menu akun " + user.getFullName());
        root.getSubMenu().addItem("Profil", e -> UI.getCurrent().navigate("profile"));
        root.getSubMenu().addItem("Keluar", e -> AuthSession.logout());
        return menu;
    }
}
