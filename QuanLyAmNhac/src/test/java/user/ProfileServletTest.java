package user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

class ProfileServletTest {

    @Test @Tag("smoke") @DisplayName("[PRF-01] Xem hồ sơ của mình")
    void ownProfile() throws Exception {
        User u = Http.newUser(2L, "testuser01", "USER");
        Http h = new Http().user(u);
        new ProfileServlet().doGet(h.req, h.resp);
        assertSame(u, h.attrs.get("profileUser"));
        verify(h.req).getRequestDispatcher("/views/profile.jsp");
    }

}
