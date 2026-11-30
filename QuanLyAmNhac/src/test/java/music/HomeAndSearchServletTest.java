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

class HomeAndSearchServletTest {

    @Test @Tag("smoke") @DisplayName("[HOME-01] Chưa đăng nhập vào /home -> chuyển /login")
    void homeRequiresLogin() throws Exception {
        HomeServlet s = new HomeServlet();
        Http h = new Http().noSession();
        s.doGet(h.req, h.resp);
        verify(h.resp).sendRedirect("/app/login");
    }

    @Test @Tag("knownBug") @DisplayName("[HOME-05] User thường không được xóa bài qua URL (BUG-12)")
    void normalUserCannotDeleteSong() throws Exception {
        SongDao dao = mock(SongDao.class);
        HomeServlet s = new HomeServlet();
        Http.inject(s, "dao", dao);
        Http h = new Http().user(Http.newUser(2L, "testuser01", "USER")).param("action", "delete").param("id", "1");

        s.doGet(h.req, h.resp);

        verify(dao, never()).delete(any());
    }

    @Test @Tag("smoke") @DisplayName("[SRCH-01] Tìm theo từ khóa -> gọi search và trả danh sách")
    void searchByKeyword() throws Exception {
        SongDao dao = mock(SongDao.class);
        List<Song> result = List.of(new Song());
        when(dao.search("mono")).thenReturn(result);
        SearchServlet s = new SearchServlet();
        Http.inject(s, "dao", dao);
        Http h = new Http().param("keyword", "mono");

        s.doGet(h.req, h.resp);

        assertSame(result, h.attrs.get("songs"));
        verify(h.req).getRequestDispatcher("/views/home.jsp");
    }

    @Test @Tag("knownBug") @DisplayName("[SRCH-05] Từ khóa rỗng không được trả bài chưa duyệt/bị khóa (BUG-14)")
    void blankKeywordMustNotListEverything() throws Exception {
        SongDao dao = mock(SongDao.class);
        SearchServlet s = new SearchServlet();
        Http.inject(s, "dao", dao);
        Http h = new Http().param("keyword", "  ");

        s.doGet(h.req, h.resp);

        verify(dao, never()).findAll();
    }
}
