package auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

class LogoutServletTest {
    LogoutServlet servlet = new LogoutServlet();

    @Test @Tag("smoke") @DisplayName("[OUT-02] Đăng xuất hủy session")
    void invalidatesSession() throws Exception {
        Http h = new Http();
        servlet.doGet(h.req, h.resp);
        verify(h.session).invalidate();
    }

    @Test @Tag("knownBug") @DisplayName("[OUT-01] Đăng xuất chuyển về /login (BUG-08)")
    void redirectsToLogin() throws Exception {
        Http h = new Http();
        servlet.doGet(h.req, h.resp);
        verify(h.resp).sendRedirect("/app/login"); // thực tế: /app/auth/login
    }
}
