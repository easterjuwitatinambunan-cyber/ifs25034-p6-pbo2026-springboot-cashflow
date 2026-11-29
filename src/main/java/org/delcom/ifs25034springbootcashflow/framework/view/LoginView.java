package org.delcom.ifs25034springbootcashflow.framework.view;

import org.delcom.ifs25034springbootcashflow.domain.entity.User;
import org.delcom.ifs25034springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25034springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25034springbootcashflow.framework.auth.AuthSession;
import org.delcom.ifs25034springbootcashflow.usecase.AuthUseCase;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("login")
@PageTitle("Masuk | Cashflow")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final IUserRepository userRepository;

    public LoginView(AuthUseCase authUseCase, IUserRepository userRepository) {
        this.userRepository = userRepository;
        setSizeFull();
        getElement().setAttribute("role", "main");
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        TextField username = new TextField("Username");
        username.setWidthFull();
        username.setAutofocus(true);
        username.setAutocomplete(com.vaadin.flow.component.textfield.Autocomplete.USERNAME);
        PasswordField password = new PasswordField("Password");
        password.setWidthFull();
        // ID elemen <input> native (bukan wrapper web component) untuk pengujian/otomasi
        assignInputId(username, "login-username");
        assignInputId(password, "login-password");

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        progress.getElement().setAttribute("aria-label", "Memproses login");

        Button submit = new Button("Masuk");
        submit.setId("login-submit");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        submit.addClickShortcut(Key.ENTER);
        submit.addClickListener(e -> {
            progress.setVisible(true);
            submit.setEnabled(false);
            try {
                User user = authUseCase.login(username.getValue(), password.getValue());
                AuthSession.login(user);
                UI.getCurrent().navigate(FinanceView.class);
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
                submit.setEnabled(true);
            }
        });

        Div card = new Div(new H1("Masuk"), new Paragraph("Catat pemasukan dan pengeluaran Anda."),
                username, password, progress, submit,
                new Paragraph(new com.vaadin.flow.component.html.Span("Belum punya akun? "),
                        new RouterLink("Daftar di sini", RegisterView.class)));
        card.addClassName("auth-card");
        add(card);
    }

    static void assignInputId(com.vaadin.flow.component.Component field, String id) {
        field.addAttachListener(e -> field.getElement().executeJs(
                "const el = this; const set = () => { if (el.inputElement) { el.inputElement.id = $0; }"
                        + " else { setTimeout(set, 50); } }; set();", id));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(userRepository) != null) {
            event.forwardTo(FinanceView.class);
        }
    }
}
