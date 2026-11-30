package auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

class ResetServletsTest {

    @Test @Tag("smoke") @DisplayName("[RST-01] Reset: username không tồn tại -> báo lỗi")
    void resetUnknownUser() throws Exception {
        UserDAO dao = mock(UserDAO.class);
        ResetPasswordServlet s = new ResetPasswordServlet();
        Http.inject(s, "userDAO", dao);
        Http h = new Http().param("username", "khongco");

        s.doPost(h.req, h.resp);

        assertEquals("Tài khoản không tồn tại", h.attrs.get("error"));
    }

    @Test @Tag("knownBug") @DisplayName("[RST-02] Chỉ biết username không được mở form đặt lại (BUG-07)")
    void resetNeedsVerification() throws Exception {
        UserDAO dao = mock(UserDAO.class);
        when(dao.findByUsername("testuser01")).thenReturn(Http.newUser(1L, "testuser01", "USER"));
        ResetPasswordServlet s = new ResetPasswordServlet();
        Http.inject(s, "userDAO", dao);
        Http h = new Http().param("username", "testuser01");

        s.doPost(h.req, h.resp);

        verify(h.req, never()).getRequestDispatcher("/user/reset-account.jsp");
    }

}
