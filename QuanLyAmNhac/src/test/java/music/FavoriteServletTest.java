package music;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

class FavoriteServletTest {
    FavoriteDAO fav = mock(FavoriteDAO.class);
    SongDao songs = mock(SongDao.class);
    FavoriteServlet s = new FavoriteServlet();
    User user = Http.newUser(2L, "testuser01", "USER");

    @BeforeEach void setUp() {
        Http.inject(s, "favoriteDAO", fav);
        Http.inject(s, "songDAO", songs);
    }

    @Test @Tag("smoke") @DisplayName("[FAV-04] Chưa đăng nhập -> chuyển /login")
    void requiresLogin() throws Exception {
        Http h = new Http().noSession().param("songId", "1");
        s.doGet(h.req, h.resp);
        verify(h.resp).sendRedirect("/app/login");
        verifyNoInteractions(fav);
    }

    @Test @Tag("smoke") @DisplayName("[FAV-01] Bài chưa yêu thích -> thêm")
    void addFavorite() throws Exception {
        Song song = new Song(); song.setId(1L);
        when(songs.findById(1L)).thenReturn(song);
        when(fav.exists(user, song)).thenReturn(false);
        Http h = new Http().user(user).param("songId", "1");

        s.doGet(h.req, h.resp);

        verify(fav).add(user, song);
        verify(h.resp).sendRedirect("/app/home");
    }

    @Test @Tag("smoke") @DisplayName("[FAV-02] Bài đã yêu thích -> bỏ")
    void removeFavorite() throws Exception {
        Song song = new Song(); song.setId(1L);
        when(songs.findById(1L)).thenReturn(song);
        when(fav.exists(user, song)).thenReturn(true);
        Http h = new Http().user(user).param("songId", "1");

        s.doGet(h.req, h.resp);

        verify(fav).remove(user, song);
    }

    @Test @Tag("knownBug") @DisplayName("[FAV-06] songId không tồn tại -> không thêm yêu thích (BUG-20)")
    void unknownSongNotAdded() throws Exception {
        when(songs.findById(99999L)).thenReturn(null);
        Http h = new Http().user(user).param("songId", "99999");

        s.doGet(h.req, h.resp);

        verify(fav, never()).add(any(), any());
    }

}
