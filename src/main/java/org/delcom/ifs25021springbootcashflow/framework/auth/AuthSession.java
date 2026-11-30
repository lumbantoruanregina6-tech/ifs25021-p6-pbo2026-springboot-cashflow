package org.delcom.ifs25021springbootcashflow.framework.auth;

import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.Cookie;
import org.delcom.ifs25021springbootcashflow.domain.entity.User;
import org.delcom.ifs25021springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25021springbootcashflow.domain.repository.IUserRepository;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Sesi login: user disimpan di VaadinSession + cookie bertanda tangan (HMAC) agar sesi dapat dipulihkan
 * setelah refresh/restart. LOGGED_OUT_KEY mencegah pemulihan otomatis setelah logout.
 */
public final class AuthSession {
    private static final String USER_KEY = "cashflow.userId";
    private static final String LOGGED_OUT_KEY = "cashflow.loggedOut";
    private static final String COOKIE = "cashflow_uid";
    private static final int COOKIE_AGE = 8 * 60 * 60;
    private static final String SECRET = secret();

    private AuthSession() {}

    public static void login(User user) {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(USER_KEY, user.getId());
        session.setAttribute(LOGGED_OUT_KEY, Boolean.FALSE);
        writeCookie(user.getId() + "." + sign(user.getId()), COOKIE_AGE);
    }

    public static void logout() {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(USER_KEY, null);
        session.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        writeCookie("", 0);
    }

    /** User yang sedang login, atau null. Memulihkan sesi dari cookie bila belum logout. */
    public static User currentUser(IUserRepository users) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) return null;
        Integer id = session.getAttribute(USER_KEY) instanceof Integer i ? i : null;
        if (id == null && !Boolean.TRUE.equals(session.getAttribute(LOGGED_OUT_KEY))) {
            id = idFromCookie();
            if (id != null) session.setAttribute(USER_KEY, id);
        }
        if (id == null) return null;
        try {
            return users.findById(id).orElse(null);
        } catch (DomainException e) {
            return null;
        }
    }

    private static Integer idFromCookie() {
        VaadinRequest request = VaadinRequest.getCurrent();
        Cookie[] cookies = request == null ? null : request.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if (!COOKIE.equals(c.getName())) continue;
            String[] parts = c.getValue().split("\\.", 2);
            if (parts.length != 2) return null;
            try {
                int id = Integer.parseInt(parts[0]);
                return sign(id).equals(parts[1]) ? id : null;
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private static void writeCookie(String value, int maxAge) {
        VaadinResponse response = VaadinService.getCurrentResponse();
        if (response == null) return;
        Cookie cookie = new Cookie(COOKIE, value);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setSecure(true);
        cookie.setMaxAge(maxAge);
        response.addCookie(cookie);
    }

    private static String sign(int id) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(Integer.toString(id).getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC tidak tersedia", e);
        }
    }

    /** SESSION_SECRET opsional (agar cookie tetap valid setelah restart); bila kosong, acak per proses. */
    private static String secret() {
        String s = System.getProperty("SESSION_SECRET");
        if (s == null || s.isBlank()) s = System.getenv("SESSION_SECRET");
        return (s == null || s.isBlank()) ? UUID.randomUUID() + UUID.randomUUID().toString() : s;
    }
}