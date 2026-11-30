package Model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;

/** Kiểm thử đơn vị logic trong entity (không cần DB). */
class EntityDefaultsTest {

    @Test @Tag("smoke") @DisplayName("[ENT-01] Song.prePersist: đặt mặc định active=true, views=0, createdDate")
    void songPrePersistDefaults() {
        Song s = new Song();
        s.prePersist();
        assertEquals(Boolean.TRUE, s.getActive());
        assertEquals(Integer.valueOf(0), s.getViews());
        assertNotNull(s.getCreatedDate());
    }

    @Test @Tag("regression") @DisplayName("[ENT-02] Song.prePersist: giữ nguyên giá trị đã đặt (active=false, views=5)")
    void songPrePersistKeepsValues() {
        Song s = new Song();
        s.setActive(false);
        s.setViews(5);
        s.prePersist();
        assertEquals(Boolean.FALSE, s.getActive());
        assertEquals(Integer.valueOf(5), s.getViews());
    }

    @Test @Tag("smoke") @DisplayName("[ENT-03] Mess: mặc định chưa đọc, prePersist đặt createdAt")
    void messDefaults() {
        Mess m = new Mess();
        assertEquals(Boolean.FALSE, m.getIsRead());
        assertNull(m.getCreatedAt());
        m.prePersist();
        assertNotNull(m.getCreatedAt());
    }

    @Test @Tag("regression") @DisplayName("[ENT-04] Song mới có status mặc định PENDING; Share mới có sharedDate")
    void defaultStatusAndShareDate() {
        assertEquals("PENDING", new Song().getStatus());
        assertNotNull(new Share().getSharedDate());
    }
}
