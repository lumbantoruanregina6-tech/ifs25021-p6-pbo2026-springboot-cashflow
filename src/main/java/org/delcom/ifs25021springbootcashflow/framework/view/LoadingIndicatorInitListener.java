package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Konfigurasi global indikator loading Vaadin agar responsif. */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {
    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(e -> {
            var cfg = e.getUI().getLoadingIndicatorConfiguration();
            cfg.setFirstDelay(150);
            cfg.setSecondDelay(1500);
            cfg.setThirdDelay(5000);
        });
    }
}
