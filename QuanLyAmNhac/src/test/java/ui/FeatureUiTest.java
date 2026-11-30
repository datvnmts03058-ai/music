package ui;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;

/**
 * Y4 – Selenium: test TÍNH NĂNG của web (ngoài auth & CRUD user đã có ở AuthUiTest/CrudUserUiTest).
 * Bao quát: trang chủ, tìm kiếm, yêu thích, playlist, thông báo, lượt nghe, hồ sơ.
 *
 * NGUYÊN TẮC "KHÔNG TẠO ACC NHIỀU": mọi test cần đăng nhập đều gọi ensureLoggedInWithTestAccount()
 * (định nghĩa 1 lần trong BaseUiTest) -> dùng lại đúng 1 tài khoản TEST_USERNAME, không đăng ký thêm.
 * Các test KHÔNG cần đăng nhập (kiểm tra chặn truy cập) thì không gọi hàm này, cũng không tạo acc.
 *
 * NHIỀU TEST Ở ĐÂY KIỂM TRA THEO KIỂU "isCrashPage()" (trang có bị lỗi 500 không) thay vì so khớp
 * đúng nội dung HTML cụ thể, vì mình chưa có file JSP thật để biết chính xác tên thẻ/ô nhập.
 * Gửi các file JSP liên quan (search.jsp, favorites.jsp, playlist.jsp, notifications.jsp...)
 * để mình thay các assert này bằng kiểm tra nội dung chính xác hơn (ví dụ đúng tên bài hát hiển thị).
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FeatureUiTest extends BaseUiTest {

    // ===================== TRANG CHỦ =====================

    @Test @Order(1) @DisplayName("[UI-HOME-01] Chưa đăng nhập vào /home -> chuyển về /login")
    void homeRequiresLogin() {
        open("/home");
        assertTrue(driver.getCurrentUrl().contains("/login"), "URL hiện tại: " + driver.getCurrentUrl());
    }

    @Test @Order(2) @DisplayName("[UI-HOME-02] Đã đăng nhập vào /home -> hiện trang chủ, không lỗi 500")
    void homeShowsForLoggedInUser() {
        ensureLoggedInWithTestAccount();
        open("/home");
        assertFalse(isCrashPage(), "Trang /home bị lỗi 500 khi đã đăng nhập");
    }

    // ===================== TÌM KIẾM =====================

    @Test @Order(3) @DisplayName("[UI-SRCH-01] Tìm kiếm với từ khóa -> không lỗi 500")
    void searchWithKeyword() {
        ensureLoggedInWithTestAccount();
        open("/search?keyword=a");
        assertFalse(isCrashPage(), "Trang tìm kiếm bị lỗi 500 với từ khóa hợp lệ");
    }

    @Test @Order(4) @DisplayName("[UI-SRCH-05] Tìm kiếm với từ khóa rỗng -> không lỗi 500 (liên quan BUG-14)")
    @Tag("knownBug")
    void searchWithBlankKeyword() {
        ensureLoggedInWithTestAccount();
        open("/search?keyword=");
        // Ở mức unit test (HomeAndSearchServletTest.blankKeywordMustNotListEverything) đã xác nhận
        // code gọi findAll() khi keyword rỗng, tức trả về TẤT CẢ bài hát kể cả chưa duyệt/bị khóa (BUG-14).
        // Ở mức UI chỉ kiểm tra chắc chắn là KHÔNG CRASH; muốn xác nhận đúng bug (lộ bài chưa duyệt)
        // cần biết tên 1 bài hát cụ thể đang ở trạng thái chưa duyệt trong DB thật của bạn.
        assertFalse(isCrashPage(), "Trang tìm kiếm bị lỗi 500 với từ khóa rỗng");
    }

    // ===================== YÊU THÍCH =====================

    @Test @Order(5) @DisplayName("[UI-FAV-04] Chưa đăng nhập bấm yêu thích -> chuyển về /login")
    void favoriteRequiresLogin() {
        open("/favorite?songId=1");
        assertTrue(driver.getCurrentUrl().contains("/login"), "URL hiện tại: " + driver.getCurrentUrl());
    }

    @Test @Order(6) @DisplayName("[UI-FAV-01] Đã đăng nhập, thêm bài songId=1 vào yêu thích -> không lỗi 500")
    void addFavoriteSong() {
        ensureLoggedInWithTestAccount();
        open("/favorite?songId=1");
        assertFalse(isCrashPage(), "Trang yêu thích bị lỗi 500 khi songId=1 tồn tại");
        open("/favorites");
        assertFalse(isCrashPage(), "Trang /favorites bị lỗi 500");
    }

    @Test @Order(7) @DisplayName("[UI-FAV-06] songId không tồn tại -> không được lỗi 500 (BUG-20)")
    @Tag("knownBug")
    void favoriteUnknownSongCrashes() {
        ensureLoggedInWithTestAccount();
        open("/favorite?songId=999999");
        // Ở mức unit test (FavoriteServletTest.unknownSongNotAdded) đã xác nhận song=null gây
        // NullPointerException trong exists() -> lỗi 500. Test UI này xác nhận lại đúng bug đó
        // xảy ra thật trên trình duyệt. Nếu code đã được sửa, assertFalse sẽ đúng và test pass.
        assertFalse(isCrashPage(), "BUG-20: /favorite?songId=999999 gây lỗi 500 (song không tồn tại)");
    }

    // ===================== PLAYLIST =====================

    @Test @Order(8) @DisplayName("[UI-PLY-01] Chưa có session vào /playlist -> chuyển về /login")
    void playlistNoSession() {
        open("/playlist");
        assertTrue(driver.getCurrentUrl().contains("/login"), "URL hiện tại: " + driver.getCurrentUrl());
    }

    @Test @Order(9) @DisplayName("[UI-PLY-03] Đã đăng nhập vào /playlist -> không lỗi 500")
    void playlistShownForLoggedInUser() {
        ensureLoggedInWithTestAccount();
        open("/playlist");
        assertFalse(isCrashPage(), "Trang /playlist bị lỗi 500 khi đã đăng nhập");
    }

    // ===================== LƯỢT NGHE =====================

    @Test @Order(10) @DisplayName("[UI-VIEW-03] id không phải số -> không được lỗi 500 (BUG-27)")
    @Tag("knownBug")
    void viewNonNumericIdCrashes() {
        ensureLoggedInWithTestAccount();
        open("/song?id=abc");
        // Ở mức unit test (PlaylistSongArtistTest.viewNonNumeric) đã xác nhận NumberFormatException.
        assertFalse(isCrashPage(), "BUG-27: /song?id=abc gây lỗi 500 (NumberFormatException)");
    }

    // ===================== THÔNG BÁO =====================

    @Test @Order(11) @DisplayName("[UI-MSG-02] Chưa đăng nhập vào /notifications -> không được lỗi 500 (BUG-28)")
    @Tag("knownBug")
    void notificationsRequireLoginNoCrash() {
        open("/notifications");
        // Ở mức unit test (MessServletsTest.notificationsNotLoggedIn) đã xác nhận u=null gây
        // NullPointerException -> lỗi 500, thay vì chuyển về /login như kỳ vọng.
        assertFalse(isCrashPage(), "BUG-28: /notifications khi chưa đăng nhập gây lỗi 500");
    }

    @Test @Order(12) @DisplayName("[UI-MSG-01] Đã đăng nhập xem /notifications -> không lỗi 500")
    void notificationsShownForLoggedInUser() {
        ensureLoggedInWithTestAccount();
        open("/notifications");
        assertFalse(isCrashPage(), "Trang /notifications bị lỗi 500 khi đã đăng nhập");
    }

    // ===================== HỒ SƠ =====================

    @Test @Order(13) @DisplayName("[UI-PRF-01] Đã đăng nhập xem /profile -> không lỗi 500")
    void profileShownForLoggedInUser() {
        ensureLoggedInWithTestAccount();
        open("/profile");
        assertFalse(isCrashPage(), "Trang /profile bị lỗi 500 khi đã đăng nhập");
    }

    // ===================== CHIA SẺ =====================

    @Test @Order(14) @DisplayName("[UI-SHR-03] Chia sẻ bài hát không tồn tại -> không lỗi 500")
    void shareUnknownSongNoCrash() {
        ensureLoggedInWithTestAccount();
        open("/share?songId=999999");
        assertFalse(isCrashPage(), "Trang chia sẻ bị lỗi 500 khi songId không tồn tại");
    }
}
