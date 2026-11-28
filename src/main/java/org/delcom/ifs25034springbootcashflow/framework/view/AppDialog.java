package org.delcom.ifs25034springbootcashflow.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;

/**
 * Dialog standar: header biru primer (#2563EB) + badge, footer abu-abu (#F3F4F6)
 * dengan tombol di kanan. Warna diatur di styles.css (vaadin-dialog-overlay::part).
 */
public class AppDialog extends Dialog {

    public AppDialog(String title, String badge) {
        setHeaderTitle(title);
        setAriaLabel(title);
        setCloseOnOutsideClick(false);
        setWidth("560px");
        setMaxWidth("96vw");
        Span badgeSpan = new Span(badge);
        badgeSpan.getElement().getThemeList().add("badge contrast");
        getHeader().add(badgeSpan);
    }

    public Button addAction(String label, Runnable action, boolean primary) {
        Button button = new Button(label, e -> action.run());
        if (primary) {
            button.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        }
        getFooter().add(button);
        return button;
    }
}
