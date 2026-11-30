package auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

import org.mindrot.jbcrypt.BCrypt;

class LoginServletTest {
    UserDAO dao = mock(UserDAO.class);
    LoginServlet servlet = new LoginServlet();

    @BeforeEach void setUp() { Http.inject(servlet, "dao", dao); }

    @Test @Tag("smoke") @DisplayName("[LOG-01] Đăng nhập đúng -> lưu session và chuyển /home")
    void validLogin() throws Exception {
        User u = Http.newUser(1L, "testuser01", "USER");
        u.setPassword(BCrypt.hashpw("Test@123", BCrypt.gensalt(4)));
        when(dao.findByUsername("testuser01")).thenReturn(u);
        Http h = new Http().param("username", "testuser01").param("password", "Test@123");

        servlet.doPost(h.req, h.resp);

        verify(h.session).setAttribute("user", u);
        verify(h.resp).sendRedirect("/app/home");
    }

    @Test @Tag("knownBug") @DisplayName("[LOG-02] Sai mật khẩu -> forward về trang đăng nhập (BUG-01)")
    void wrongPasswordForwardsToLoginPage() throws Exception {
        User u = Http.newUser(1L, "testuser01", "USER");
        u.setPassword(BCrypt.hashpw("Test@123", BCrypt.gensalt(4)));
        when(dao.findByUsername("testuser01")).thenReturn(u);
        Http h = new Http().param("username", "testuser01").param("password", "sai");

        servlet.doPost(h.req, h.resp);

        assertNotNull(h.attrs.get("error"));
        verify(h.req).getRequestDispatcher("/user/login.jsp"); // thực tế: /login.jsp -> 404
    }

    @Test @Tag("knownBug") @DisplayName("[LOG-05] Tài khoản mật khẩu thô (admin tạo) không được gây lỗi 500 (BUG-03)")
    void plainPasswordAccountDoesNotCrash() throws Exception {
        User u = Http.newUser(2L, "u2", "USER");
        u.setPassword("123"); // lưu thô như UserServlet
        when(dao.findByUsername("u2")).thenReturn(u);
        Http h = new Http().param("username", "u2").param("password", "123");

        assertDoesNotThrow(() -> servlet.doPost(h.req, h.resp));
    }

}
