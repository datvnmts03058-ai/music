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

class ChangePasswordServletTest {
    UserDAO dao = mock(UserDAO.class);
    ChangePasswordServlet servlet = new ChangePasswordServlet();

    @BeforeEach void setUp() { Http.inject(servlet, "userDAO", dao); }

    private Http request(String old, String nu, String confirm) throws Exception {
        return new Http().param("username", "testuser01").param("oldPassword", old)
                .param("newPassword", nu).param("confirmPassword", confirm);
    }

    @Test @Tag("knownBug") @DisplayName("[CHG-01] Mật khẩu cũ đúng (BCrypt) -> đổi thành công (BUG-02)")
    void changeWithBcryptAccount() throws Exception {
        User u = Http.newUser(1L, "testuser01", "USER");
        u.setPassword(BCrypt.hashpw("Test@123", BCrypt.gensalt(4)));
        when(dao.findByUsername("testuser01")).thenReturn(u);
        Http h = request("Test@123", "New@456", "New@456").user(u);

        servlet.doPost(h.req, h.resp);

        assertNotNull(h.attrs.get("success"));
    }

    @Test @Tag("knownBug") @DisplayName("[CHG-03] Mật khẩu mới phải được băm BCrypt (BUG-02)")
    void newPasswordIsHashed() throws Exception {
        User u = Http.newUser(1L, "testuser01", "USER");
        u.setPassword("old"); // để nhánh đổi chạy được với code hiện tại
        when(dao.findByUsername("testuser01")).thenReturn(u);
        Http h = request("old", "New@456", "New@456").user(u);

        servlet.doPost(h.req, h.resp);

        assertTrue(u.getPassword().startsWith("$2"));
    }

}
