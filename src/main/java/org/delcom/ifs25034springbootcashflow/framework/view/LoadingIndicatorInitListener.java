package org.delcom.ifs25034springbootcashflow.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Konfigurasi loading indicator global Vaadin (delay responsif + bar bercahaya di atas layar). */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent -> {
            var indicator = uiEvent.getUI().getLoadingIndicatorConfiguration();
            indicator.setFirstDelay(150);
            indicator.setSecondDelay(600);
            indicator.setThirdDelay(1500);
        });
    }
}
