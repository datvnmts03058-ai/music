package messange;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import testsupport.Http;
import Model.*;
import Dao.*;

import java.util.List;

class MessServletsTest {

    @Test @Tag("smoke") @DisplayName("[MSG-01] Xem danh sách thông báo")
    void listNotifications() throws Exception {
        MessDao dao = mock(MessDao.class);
        User u = Http.newUser(2L, "testuser01", "USER");
        when(dao.findByUser(2L)).thenReturn(List.of(new Mess()));
        when(dao.countUnread(2L)).thenReturn(1L);
        MessServlet s = new MessServlet();
        Http.inject(s, "dao", dao);
        Http h = new Http().user(u);

        s.doGet(h.req, h.resp);

        assertEquals(1L, h.attrs.get("unreadCount"));
        verify(h.req).getRequestDispatcher("/user/Mess.jsp");
    }

    @Test @Tag("knownBug") @DisplayName("[MSG-02] Chưa đăng nhập xem thông báo -> không ném NPE (BUG-28)")
    void notificationsNotLoggedIn() throws Exception {
        MessServlet s = new MessServlet();
        Http.inject(s, "dao", mock(MessDao.class));
        Http h = new Http();
        assertDoesNotThrow(() -> s.doGet(h.req, h.resp));
    }

    @Test @Tag("smoke") @DisplayName("[MSG-03] Đánh dấu đã đọc")
    void markRead() throws Exception {
        MessDao dao = mock(MessDao.class);
        MarkReadServlet s = new MarkReadServlet();
        Http.inject(s, "dao", dao);
        Http h = new Http().param("id", "5");
        s.doGet(h.req, h.resp);
        verify(dao).markAsRead(5L);
        h.resp.getWriter().flush();
        assertEquals("ok", h.body.toString());
    }


    @Test @Tag("smoke") @DisplayName("[MSG-07] Gửi thông báo cho 1 user")
    void sendToOneUser() throws Exception {
        MessDao dao = mock(MessDao.class);
        SendMessServlet s = new SendMessServlet();
        Http.inject(s, "dao", dao);
        Http h = new Http().user(Http.newUser(9L, "admin01", "ADMIN"))
                .param("title", "Chào").param("content", "Nội dung").param("userId", "2");

        s.doPost(h.req, h.resp);

        ArgumentCaptor<Mess> c = ArgumentCaptor.forClass(Mess.class);
        verify(dao).create(c.capture());
        assertEquals(2L, c.getValue().getUser().getId());
        assertFalse(c.getValue().getIsRead());
    }

    @Test @Tag("knownBug") @DisplayName("[MSG-09] User thường không được gửi thông báo (BUG-31)")
    void sendRequiresAdmin() throws Exception {
        MessDao dao = mock(MessDao.class);
        SendMessServlet s = new SendMessServlet();
        Http.inject(s, "dao", dao);
        Http h = new Http().user(Http.newUser(2L, "testuser01", "USER"))
                .param("title", "Spam").param("content", "x").param("userId", "3");
        s.doPost(h.req, h.resp);
        verify(dao, never()).create(any());
    }

}
