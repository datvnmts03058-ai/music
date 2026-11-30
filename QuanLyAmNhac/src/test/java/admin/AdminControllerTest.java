package admin;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

class AdminControllerTest {
    SongDao songDao = mock(SongDao.class);
    AdminController c = new AdminController();
    User admin = Http.newUser(9L, "admin01", "ADMIN");
    User normal = Http.newUser(2L, "testuser01", "USER");

    @BeforeEach void setUp() { Http.inject(c, "songDao", songDao); }

    @Test @Tag("smoke") @DisplayName("[ADM-02] User thường vào /AdminController -> chuyển /home")
    void nonAdminGetRedirected() throws Exception {
        Http h = new Http().user(normal);
        c.doGet(h.req, h.resp);
        verify(h.resp).sendRedirect("/app/home");
    }

    @Test @Tag("smoke") @DisplayName("[ADM-03] User thường POST -> 403")
    void nonAdminPostForbidden() throws Exception {
        Http h = new Http().user(normal).param("action", "delete").param("id", "1");
        c.doPost(h.req, h.resp);
        verify(h.resp).sendError(403);
        verify(songDao, never()).delete(any());
    }

    @Test @Tag("smoke") @DisplayName("[ADM-06] Admin khóa bài hát")
    void adminLocksSong() throws Exception {
        Http h = new Http().user(admin).param("action", "lock").param("id", "1");
        c.doPost(h.req, h.resp);
        verify(songDao).lockSong(1L);
        h.resp.getWriter().flush();
        assertTrue(h.body.toString().contains("success"));
    }

    @Test @Tag("regression") @DisplayName("[ADM-10] action không hợp lệ -> 400")
    void invalidAction() throws Exception {
        Http h = new Http().user(admin).param("action", "abc");
        c.doPost(h.req, h.resp);
        verify(h.resp).sendError(400, "Invalid action");
    }

}
