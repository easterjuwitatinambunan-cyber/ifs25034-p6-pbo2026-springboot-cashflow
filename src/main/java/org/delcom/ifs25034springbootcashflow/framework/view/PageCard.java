package org.delcom.ifs25034springbootcashflow.framework.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;

/** Kartu konten halaman. */
public class PageCard extends Div {

    public PageCard(String title) {
        addClassName("page-card");
        if (title != null && !title.isBlank()) {
            add(new H2(title));
        }
    }
}
