package org.delcom.ifs25034springbootcashflow.framework.view;

import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25034springbootcashflow.framework.auth.AuthSession;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;

/** Basis view terproteksi: wajib login; subclass dapat membatasi role lewat allowed(). */
public abstract class ProtectedView extends VerticalLayout implements BeforeEnterObserver {

    protected final IUserRepository userRepository;
    protected User user;
    private boolean built;

    protected ProtectedView(IUserRepository userRepository) {
        this.userRepository = userRepository;
        setSizeFull();
        getElement().setAttribute("role", "main");
        setPadding(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User current = AuthSession.currentUser(userRepository);
        if (current == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        if (!allowed(current)) {
            event.forwardTo(FinanceView.class);
            return;
        }
        user = current;
        if (!built) {
            built = true;
            build();
        }
    }

    protected boolean allowed(User candidate) {
        return true;
    }

    /** Dipanggil sekali setelah user login tervalidasi; field user sudah terisi. */
    protected abstract void build();
}
