package org.delcom.ifs25034springbootcashflow.framework.view;

import org.delcom.ifs25034springbootcashflow.adapter.presenter.FinancePresenter;
import org.delcom.ifs25034springbootcashflow.domain.entity.Role;
import org.delcom.ifs25034springbootcashflow.domain.entity.SortOption;
import org.delcom.ifs25034springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25034springbootcashflow.domain.entity.TransactionTypeFilter;
import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25034springbootcashflow.usecase.FinanceUseCase;
import org.delcom.ifs25034springbootcashflow.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Transaksi pengguna lain, read-only (hanya ADMIN). */
@Route(value = "user-transactions", layout = MainLayout.class)
@PageTitle("Transaksi Pengguna | Cashflow")
public class UserTransactionsView extends ProtectedView implements HasUrlParameter<Integer> {

    private final FinanceUseCase finance;
    private final UserUseCase userUseCase;
    private final FinancePresenter presenter;
    private final Grid<Transaction> grid = new Grid<>();
    private final Paragraph info = new Paragraph();
    private final PageCard card = new PageCard("Transaksi Pengguna");
    private Integer targetUserId;
    private boolean ready;

    public UserTransactionsView(IUserRepository userRepository, FinanceUseCase finance,
                                UserUseCase userUseCase, FinancePresenter presenter) {
        super(userRepository);
        this.finance = finance;
        this.userUseCase = userUseCase;
        this.presenter = presenter;
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter Integer userId) {
        this.targetUserId = userId;
        if (ready) {
            reload();
        }
    }

    @Override
    protected boolean allowed(User candidate) {
        return candidate.getRole() == Role.ADMIN;
    }

    @Override
    protected void build() {
        card.setSizeFull();
        GridStyles.apply(grid);
        grid.addColumn(Transaction::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        grid.addColumn(Transaction::getDescription).setHeader("Keterangan").setSortable(true);
        grid.addColumn(t -> presenter.formatMoney(t.getAmount())).setHeader("Jumlah")
                .setComparator(Transaction::getAmount).setAutoWidth(true);
        grid.addColumn(t -> t.getType().label()).setHeader("Tipe").setSortable(true).setAutoWidth(true);
        grid.addColumn(t -> presenter.formatDate(t.getCreatedAt())).setHeader("Waktu")
                .setComparator(Transaction::getCreatedAt).setAutoWidth(true);
        grid.setSizeFull();

        Button back = new Button("Kembali ke daftar pengguna", e -> UI.getCurrent().navigate("users"));
        card.add(back, info, grid);
        add(card);
        ready = true;
        reload();
    }

    private void reload() {
        if (targetUserId == null) {
            info.setText("Pilih pengguna dari menu Pengguna untuk melihat transaksinya.");
            grid.setItems(java.util.List.of());
            return;
        }
        try {
            User target = userUseCase.getUser(targetUserId);
            var summary = finance.getSummary(target.getId());
            info.setText(target.getFullName() + " (" + target.getUsername() + ") - "
                    + presenter.formatBalance(summary.balance()) + " (hanya lihat)");
            grid.setItems(finance.listTransactions(target.getId(), "", TransactionTypeFilter.ALL,
                    SortOption.NEWEST_FIRST));
        } catch (DomainException e) {
            info.setText(e.getMessage());
            grid.setItems(java.util.List.of());
        }
    }
}
