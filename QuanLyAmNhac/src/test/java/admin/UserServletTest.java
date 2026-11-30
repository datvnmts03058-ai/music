package admin;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

class UserServletTest {
    UserDAO dao = mock(UserDAO.class);
    UserServlet s = new UserServlet();
    User admin = Http.newUser(9L, "admin01", "ADMIN");

    @BeforeEach void setUp() { Http.inject(s, "dao", dao); }

    private Http createRequest() throws Exception {
        return new Http().user(admin).param("action", "create").param("username", "u2")
                .param("password", "123456").param("fullname", "U Hai")
                .param("email", "u2@gmail.com").param("role", "USER");
    }

    @Test @Tag("smoke") @DisplayName("[USR-02] User thường vào /users -> chuyển /home")
    void nonAdminRedirected() throws Exception {
        Http h = new Http().user(Http.newUser(2L, "testuser01", "USER"));
        s.doGet(h.req, h.resp);
        verify(h.resp).sendRedirect("/app/home");
    }

    @Test @Tag("knownBug") @DisplayName("[USR-04] Admin tạo user -> mật khẩu phải băm BCrypt (BUG-03)")
    void createdUserPasswordHashed() throws Exception {
        Http h = createRequest();
        s.doPost(h.req, h.resp);
        ArgumentCaptor<User> c = ArgumentCaptor.forClass(User.class);
        verify(dao).create(c.capture());
        assertTrue(c.getValue().getPassword().startsWith("$2"));
    }

    @Test @Tag("knownBug") @DisplayName("[USR-05] Tạo user trùng username phải bị chặn (BUG-38)")
    void duplicateUsernameBlocked() throws Exception {
        when(dao.exists("u2")).thenReturn(true);
        Http h = createRequest();
        s.doPost(h.req, h.resp);
        verify(dao, never()).create(any());
    }
}
