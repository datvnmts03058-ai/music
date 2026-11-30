package auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

class RegisterServletTest {
    UserDAO dao = mock(UserDAO.class);
    RegisterServlet servlet = new RegisterServlet();

    @BeforeEach void setUp() { Http.inject(servlet, "dao", dao); }

    @Test @Tag("smoke") @DisplayName("[REG-01] Đăng ký hợp lệ -> mật khẩu BCrypt, role USER, chuyển /login")
    void validRegister() throws Exception {
        when(dao.exists("testuser01")).thenReturn(false);
        Http h = new Http().param("username", "testuser01").param("password", "Test@123")
                .param("fullname", "Nguyễn Văn A").param("email", "a@gmail.com");

        servlet.doPost(h.req, h.resp);

        ArgumentCaptor<User> c = ArgumentCaptor.forClass(User.class);
        verify(dao).create(c.capture());
        assertEquals("USER", c.getValue().getRole());
        assertTrue(c.getValue().getPassword().startsWith("$2"));
        verify(h.resp).sendRedirect("/app/login");
    }

    @Test @Tag("smoke") @DisplayName("[REG-02] Username đã tồn tại -> báo lỗi, không tạo")
    void duplicateUsername() throws Exception {
        when(dao.exists("testuser01")).thenReturn(true);
        Http h = new Http().param("username", "testuser01").param("password", "Test@123");

        servlet.doPost(h.req, h.resp);

        verify(dao, never()).create(any());
        assertEquals("Tên đăng nhập đã tồn tại!", h.attrs.get("message"));
    }

    @Test @Tag("knownBug") @DisplayName("[REG-03] Username rỗng phải bị từ chối (BUG-09)")
    void emptyUsernameRejected() throws Exception {
        Http h = new Http().param("username", "").param("password", "Test@123");

        servlet.doPost(h.req, h.resp);

        verify(dao, never()).create(any());
    }

    @Test @Tag("regression") @DisplayName("[REG-09] Tham số role=ADMIN bị bỏ qua, luôn là USER")
    void roleParameterIgnored() throws Exception {
        Http h = new Http().param("username", "evil").param("password", "x").param("role", "ADMIN");

        servlet.doPost(h.req, h.resp);

        ArgumentCaptor<User> c = ArgumentCaptor.forClass(User.class);
        verify(dao).create(c.capture());
        assertEquals("USER", c.getValue().getRole());
    }
}
