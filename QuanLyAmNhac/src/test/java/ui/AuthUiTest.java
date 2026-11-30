package ui;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;

/**
 * Y4 – Selenium: đăng ký và đăng nhập.
 * Dùng TEST_USERNAME/TEST_PASSWORD (cố định, khai báo trong BaseUiTest) cho mọi test,
 * không tạo tài khoản mới theo timestamp nữa.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthUiTest extends BaseUiTest {

    @Test @Order(1) @DisplayName("[UI-SETUP] Đảm bảo tài khoản test tồn tại (đăng ký nếu chưa có)")
    void ensureTestAccountExists() {
        ensureLoggedInWithTestAccount();
        assertTrue(driver.getCurrentUrl().contains("/home"));
    }

    @Test @Order(2) @DisplayName("[UI-REG-02] Đăng ký trùng username -> hiện thông báo")
    void registerDuplicate() {
        open("/register");
        type("username", TEST_USERNAME); // cố tình trùng với tài khoản cố định
        type("password", TEST_PASSWORD);
        type("fullname", "Trùng");
        type("email", "dup@example.com");
        demoPause();
        driver.findElement(By.name("username")).submit();
        demoPause(1200);
        assertTrue(driver.getPageSource().contains("Tên đăng nhập đã tồn tại"));
    }

    @Test @Order(3) @DisplayName("[UI-LOG-01] Đăng nhập đúng -> vào /home")
    void loginSuccess() {
        login(TEST_USERNAME, TEST_PASSWORD);
        waitUrlContains("/home");
    }

    @Test @Order(4) @DisplayName("[UI-LOG-02] Đăng nhập sai mật khẩu -> thấy thông báo lỗi (BUG-01)")
    @Tag("knownBug")
    void loginWrongPassword() {
        login(TEST_USERNAME, "sai-mat-khau");
        demoPause(1200);
        assertTrue(driver.getPageSource().contains("Sai tài khoản hoặc mật khẩu"));
    }

    @Test @Order(5) @DisplayName("[UI-OUT-01] Đăng xuất -> về trang đăng nhập (BUG-08)")
    @Tag("knownBug")
    void logout() {
        login(TEST_USERNAME, TEST_PASSWORD);
        waitUrlContains("/home");
        open("/logout");
        demoPause(1000);
        assertTrue(driver.getCurrentUrl().endsWith("/login"), "URL hiện tại: " + driver.getCurrentUrl());
    }
}
