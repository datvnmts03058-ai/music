package testsupport;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import Model.User;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Dựng sẵn request/response/session giả (Mockito) cho test controller (servlet). */
public class Http {

    public final HttpServletRequest req = mock(HttpServletRequest.class);
    public final HttpServletResponse resp = mock(HttpServletResponse.class);
    public final HttpSession session = mock(HttpSession.class);
    public final RequestDispatcher dispatcher = mock(RequestDispatcher.class);
    public final Map<String, String> params = new HashMap<>();
    public final Map<String, Object> attrs = new HashMap<>();
    public final StringWriter body = new StringWriter();

    public Http() throws IOException {
        when(req.getContextPath()).thenReturn("/app");
        when(req.getParameter(anyString())).thenAnswer(i -> params.get(i.<String>getArgument(0)));
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        doAnswer(i -> { attrs.put(i.getArgument(0), i.getArgument(1)); return null; })
                .when(req).setAttribute(anyString(), any());
        when(req.getAttribute(anyString())).thenAnswer(i -> attrs.get(i.<String>getArgument(0)));
        when(resp.getWriter()).thenReturn(new PrintWriter(body));
        when(req.getSession()).thenReturn(session);
        when(req.getSession(anyBoolean())).thenReturn(session);
    }

    public Http param(String k, String v) { params.put(k, v); return this; }

    /** Đăng nhập giả: session.getAttribute("user") trả về u. */
    public Http user(User u) { when(session.getAttribute("user")).thenReturn(u); return this; }

    /** Chưa có session (getSession(false) = null). */
    public Http noSession() { when(req.getSession(false)).thenReturn(null); return this; }

    public static User newUser(Long id, String username, String role) {
        User u = new User();
        u.setId(id);
        u.setUsername(username);
        u.setRole(role);
        u.setEmail(username + "@gmail.com");
        return u;
    }

    /** Gán mock DAO vào field (private/package) của servlet. */
    public static void inject(Object target, String field, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Không inject được field " + field, e);
        }
    }
}
