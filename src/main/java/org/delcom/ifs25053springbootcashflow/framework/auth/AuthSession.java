package org.delcom.ifs25053springbootcashflow.framework.auth;

import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.VaadinServletResponse;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.Cookie;
import org.delcom.ifs25053springbootcashflow.domain.PasswordHasher;
import org.delcom.ifs25053springbootcashflow.domain.entity.User;
import org.delcom.ifs25053springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25053springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25053springbootcashflow.domain.repository.IUserRepository;

public final class AuthSession {
    public static final String USER_ID_KEY = "cashflow_user_id";
    public static final String LOGGED_OUT_KEY = "cashflow_logged_out";
    public static final String COOKIE_NAME = "cashflow_uid";
    private static final int COOKIE_MAX_AGE = 8 * 60 * 60;

    private AuthSession() {}

    public static void login(User user) {
        VaadinSession vs = VaadinSession.getCurrent();
        vs.setAttribute(USER_ID_KEY, user.id());
        vs.getSession().removeAttribute(LOGGED_OUT_KEY);
        writeCookie(token(user), COOKIE_MAX_AGE);
    }

    public static void logout() {
        VaadinSession vs = VaadinSession.getCurrent();
        vs.setAttribute(USER_ID_KEY, null);
        vs.getSession().setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        writeCookie("", 0);
    }

    /** Mengembalikan user aktif, atau null jika belum login. Memulihkan sesi dari cookie setelah refresh. */
    public static User currentUser(IUserRepository repo) {
        VaadinSession vs = VaadinSession.getCurrent();
        if (vs == null) return null;
        if (vs.getAttribute(USER_ID_KEY) instanceof Integer id) return repo.findById(id).orElse(null);
        if (Boolean.TRUE.equals(vs.getSession().getAttribute(LOGGED_OUT_KEY))) return null;
        return restore(vs, repo);
    }

    public static User requireUser(IUserRepository repo) throws DomainException {
        User user = currentUser(repo);
        if (user == null) throw new ValidationException("Sesi berakhir, silakan login ulang");
        return user;
    }

    private static User restore(VaadinSession vs, IUserRepository repo) {
        VaadinRequest request = VaadinService.getCurrentRequest();
        if (!(request instanceof VaadinServletRequest servletRequest)) return null;
        Cookie[] cookies = servletRequest.getHttpServletRequest().getCookies();
        if (cookies == null) return null;
        for (Cookie cookie : cookies) {
            if (!COOKIE_NAME.equals(cookie.getName())) continue;
            String value = cookie.getValue();
            int dash = value.indexOf('-');
            if (dash < 1) return null;
            try {
                User user = repo.findById(Integer.parseInt(value.substring(0, dash))).orElse(null);
                if (user != null && token(user).equals(value)) {
                    vs.setAttribute(USER_ID_KEY, user.id());
                    return user;
                }
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /** Token bertanda tangan: id + hash(id:passwordHash), sehingga tidak bisa dipalsukan hanya dengan mengganti id. */
    private static String token(User user) {
        return user.id() + "-" + PasswordHasher.hash(user.id() + ":" + user.passwordHash());
    }

    private static void writeCookie(String value, int maxAge) {
        VaadinResponse response = VaadinService.getCurrentResponse();
        if (!(response instanceof VaadinServletResponse servletResponse)) return;
        Cookie cookie = new Cookie(COOKIE_NAME, value);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(maxAge);
        servletResponse.getHttpServletResponse().addCookie(cookie);
    }
}