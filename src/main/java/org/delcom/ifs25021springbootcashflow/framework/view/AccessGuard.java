package GANTI_DENGAN_PACKAGE_LOGINVIEW;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

@Component
public class AccessGuard implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent ->
                uiEvent.getUI().addBeforeEnterListener(this::beforeEnter));
    }

    private void beforeEnter(BeforeEnterEvent event) {
        Class<?> target = event.getNavigationTarget();

        boolean isPublicPage = target == LoginView.class
                || target == RegisterView.class;

        if (!isPublicPage && !AuthSession.isLoggedIn()) {
            event.forwardTo(LoginView.class);
        }
    }
}