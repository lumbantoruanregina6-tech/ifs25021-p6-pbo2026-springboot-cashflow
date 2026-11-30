package org.delcom.ifs25021springbootcashflow.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/**
 * Konfigurasi global Vaadin: indikator loading, serta <title> dan meta description pada HTML awal
 * (dibaca Lighthouse/Axe sebelum JavaScript mengganti judul sesuai @PageTitle).
 */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {
    static final String DEFAULT_TITLE = "Cashflow";
    static final String DESCRIPTION = "Aplikasi pencatat pemasukan dan pengeluaran dengan bantuan AI.";

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(e -> {
            var cfg = e.getUI().getLoadingIndicatorConfiguration();
            cfg.setFirstDelay(150);
            cfg.setSecondDelay(1500);
            cfg.setThirdDelay(5000);
        });
        event.addIndexHtmlRequestListener(response -> {
            var document = response.getDocument();
            document.title(DEFAULT_TITLE);
            document.head().appendElement("meta").attr("name", "description").attr("content", DESCRIPTION);
        });
    }
}