package org.delcom.ifs25034springbootcashflow.framework.view;

import org.delcom.ifs25034springbootcashflow.domain.entity.Role;
import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25034springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Daftar seluruh pengguna (hanya ADMIN). */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | Cashflow")
public class UsersView extends ProtectedView {

    private final UserUseCase userUseCase;

    public UsersView(IUserRepository userRepository, UserUseCase userUseCase) {
        super(userRepository);
        this.userUseCase = userUseCase;
    }

    @Override
    protected boolean allowed(User candidate) {
        return candidate.getRole() == Role.ADMIN;
    }

    @Override
    protected void build() {
        PageCard card = new PageCard("Daftar Pengguna");
        card.setSizeFull();
        Grid<User> grid = new Grid<>();
        GridStyles.apply(grid);
        grid.addColumn(User::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(User::getUsername).setHeader("Username").setSortable(true);
        grid.addColumn(User::getFullName).setHeader("Nama lengkap").setSortable(true);
        grid.addColumn(u -> u.getRole().name()).setHeader("Role").setSortable(true);
        grid.addComponentColumn(u -> {
            Button open = new Button("Lihat Transaksi",
                    e -> UI.getCurrent().navigate("user-transactions/" + u.getId()));
            open.addThemeVariants(ButtonVariant.LUMO_SMALL);
            return open;
        }).setHeader("Aksi");
        grid.setItems(userUseCase.listUsers());
        grid.setSizeFull();
        card.add(grid);
        add(card);
    }
}
