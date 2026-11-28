package org.delcom.ifs25034springbootcashflow.framework.auth;

import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;

/**
 * Sesi login di sisi server (VaadinSession + HTTP session). Hanya ID pengguna yang disimpan
 * di server, sehingga tidak ada cookie ID yang bisa dipalsukan browser. Refresh halaman tetap
 * login (sesi sama); setelah logout sesi di-invalidate dan LOGGED_OUT_KEY mencegah restore.
 */
public final class AuthSession {

    static final String USER_ID_KEY = "cashflow.user-id";
    static final String LOGGED_OUT_KEY = "cashflow.logged-out";

    private AuthSession() {
    }

    public static void login(User user) {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(LOGGED_OUT_KEY, null);
        session.setAttribute(USER_ID_KEY, user.getId());
    }

    public static User currentUser(IUserRepository users) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null || Boolean.TRUE.equals(session.getAttribute(LOGGED_OUT_KEY))) {
            return null;
        }
        Object id = session.getAttribute(USER_ID_KEY);
        if (id instanceof Integer userId) {
            return users.findById(userId).orElse(null);
        }
        return null;
    }

    public static void logout() {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(USER_ID_KEY, null);
        session.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        UI.getCurrent().getPage().setLocation("/login");
        session.getSession().invalidate();
    }
}
