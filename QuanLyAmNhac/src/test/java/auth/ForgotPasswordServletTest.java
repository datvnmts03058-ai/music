package auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

class ForgotPasswordServletTest {
    UserDAO dao = mock(UserDAO.class);
    ForgotPasswordServlet servlet = new ForgotPasswordServlet();

    @BeforeEach void setUp() { Http.inject(servlet, "userDAO", dao); }

    @Test @Tag("smoke") @DisplayName("[FGT-02] Email không khớp -> báo lỗi")
    void wrongEmail() throws Exception {
        when(dao.findByUsername("testuser01")).thenReturn(Http.newUser(1L, "testuser01", "USER"));
        Http h = new Http().param("username", "testuser01").param("email", "sai@gmail.com");

        servlet.doPost(h.req, h.resp);

        assertEquals("Email không đúng", h.attrs.get("error"));
    }

    @Test @Tag("smoke") @DisplayName("[FGT-03] Username không tồn tại -> báo lỗi")
    void unknownUser() throws Exception {
        Http h = new Http().param("username", "khongco").param("email", "a@gmail.com");

        servlet.doPost(h.req, h.resp);

        assertEquals("Không tìm thấy tài khoản", h.attrs.get("error"));
    }

    @Test @Tag("knownBug") @DisplayName("[FGT-01] Không được hiển thị mật khẩu ra màn hình (BUG-05)")
    void passwordNeverExposed() throws Exception {
        User u = Http.newUser(1L, "testuser01", "USER");
        u.setPassword("$2a$10$hashhashhash");
        when(dao.findByUsername("testuser01")).thenReturn(u);
        Http h = new Http().param("username", "testuser01").param("email", "testuser01@gmail.com");

        servlet.doPost(h.req, h.resp);

        assertNull(h.attrs.get("password"));
    }
}
