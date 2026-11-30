package admin;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

import java.util.List;

class ApprovalServletTest {
    @Test @Tag("knownBug") @DisplayName("[ADM-20] User thường không được vào trang duyệt bài (BUG-35)")
    void nonAdminCannotOpenApproval() throws Exception {
        SongDao dao = mock(SongDao.class);
        when(dao.findPendingSongs()).thenReturn(List.of());
        ApprovalServlet s = new ApprovalServlet();
        Http.inject(s, "dao", dao);
        Http h = new Http().user(Http.newUser(2L, "testuser01", "USER"));

        s.doGet(h.req, h.resp);

        verify(h.req, never()).getRequestDispatcher("/admin/song_approval.jsp");
    }
}
