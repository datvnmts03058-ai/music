package music;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

import org.mockito.MockedStatic;
import utils.MailUtil;

class ShareServletTest {
    SongDao songs = mock(SongDao.class);
    ShareDao shares = mock(ShareDao.class);
    ShareServlet s = new ShareServlet();

    @BeforeEach void setUp() {
        Http.inject(s, "songDao", songs);
        Http.inject(s, "shareDao", shares);
    }

    private Song song() {
        Song song = new Song(); song.setId(1L); song.setTitle("Bài A"); song.setArtist("Mono");
        return song;
    }

    @Test @Tag("smoke") @DisplayName("[SHR-03] Bài hát không tồn tại -> báo lỗi")
    void songNotFound() throws Exception {
        Http h = new Http().param("songId", "99").param("email", "b@gmail.com");
        s.service(h.req, h.resp);
        assertEquals("Không tìm thấy bài hát!", h.attrs.get("error"));
        verify(h.req).getRequestDispatcher("/views/Share.jsp");
    }

    @Test @Tag("smoke") @DisplayName("[SHR-01] Chia sẻ hợp lệ -> lưu Share và gửi mail")
    void shareSuccess() throws Exception {
        when(songs.findById(1L)).thenReturn(song());
        Http h = new Http().user(Http.newUser(2L, "testuser01", "USER"))
                .param("songId", "1").param("email", "b@gmail.com").param("message", "Nghe thử");
        try (MockedStatic<MailUtil> mail = mockStatic(MailUtil.class)) {
            s.service(h.req, h.resp);
            mail.verify(() -> MailUtil.sendMail(eq("b@gmail.com"), anyString(), anyString()));
        }
        verify(shares).create(any(Share.class));
        assertEquals("Gửi thành công!", h.attrs.get("msg"));
    }


}
