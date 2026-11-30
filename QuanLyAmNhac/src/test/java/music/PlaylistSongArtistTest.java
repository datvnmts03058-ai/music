package music;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

import java.util.List;

class PlaylistSongArtistTest {

    // ---------- Playlist ----------
    @Test @Tag("smoke") @DisplayName("[PLY-01] Chưa có session -> chuyển /login")
    void playlistNoSession() throws Exception {
        PlaylistServlet s = new PlaylistServlet();
        Http h = new Http().noSession();
        s.doGet(h.req, h.resp);
        verify(h.resp).sendRedirect("/app/login");
    }

    @Test @Tag("knownBug") @DisplayName("[PLY-02] Có session nhưng chưa đăng nhập -> chuyển /login (BUG-21)")
    void playlistSessionWithoutUser() throws Exception {
        PlaylistServlet s = new PlaylistServlet();
        Http.inject(s, "favoriteDAO", mock(FavoriteDAO.class));
        Http h = new Http(); // session tồn tại nhưng không có attribute user
        s.doGet(h.req, h.resp);
        verify(h.resp).sendRedirect("/app/login");
    }

    @Test @Tag("smoke") @DisplayName("[PLY-03] Đã đăng nhập -> hiển thị playlist")
    void playlistShown() throws Exception {
        FavoriteDAO fav = mock(FavoriteDAO.class);
        User u = Http.newUser(2L, "testuser01", "USER");
        when(fav.findByUser(u)).thenReturn(List.of());
        PlaylistServlet s = new PlaylistServlet();
        Http.inject(s, "favoriteDAO", fav);
        Http h = new Http().user(u);
        s.doGet(h.req, h.resp);
        verify(h.req).getRequestDispatcher("/views/playlist.jsp");
    }

    // ---------- Lượt nghe ----------
    @Test @Tag("smoke") @DisplayName("[VIEW-01] POST /song tăng lượt nghe")
    void increaseViews() throws Exception {
        SongDao dao = mock(SongDao.class);
        SongServlet s = new SongServlet();
        Http.inject(s, "dao", dao);
        Http h = new Http().param("id", "1");
        s.doPost(h.req, h.resp);
        verify(dao).increaseView(1L);
        h.resp.getWriter().flush();
        assertEquals("success", h.body.toString());
    }

    @Test @Tag("knownBug") @DisplayName("[VIEW-03] id không phải số -> không ném lỗi (BUG-27)")
    void viewNonNumeric() throws Exception {
        SongServlet s = new SongServlet();
        Http.inject(s, "dao", mock(SongDao.class));
        Http h = new Http().param("id", "abc");
        assertDoesNotThrow(() -> s.doPost(h.req, h.resp));
    }


    // ---------- Ca sĩ ----------
}
