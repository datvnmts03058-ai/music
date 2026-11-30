package ui;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Y4 – Selenium: CRUD trang quản lý người dùng (/users, chỉ ADMIN).
 * Create/Update dùng ô nhập thật của form (tên: username, password, fullname, email, role).
 * Delete gửi POST qua form tạo bằng JS (không phụ thuộc nút xóa trong JSP) – xem phần ĐIỀU CHỈNH nếu muốn bấm nút thật.
 *
 * LƯU Ý QUAN TRỌNG: nếu @BeforeEach loginAsAdmin() báo lỗi
 * "waiting for url to contain /home. Current url: .../login", nghĩa là đăng nhập THẤT BẠI,
 * KHÔNG liên quan tới việc hiện/ẩn cửa sổ Chrome. Kiểm tra lại:
 *  1) Đã truyền đúng -Dadmin.username=... -Dadmin.password=... trong VM arguments của Run Configuration chưa.
 *  2) Tài khoản đó có thật trong DB và đúng là role ADMIN không.
 *  3) Mật khẩu của tài khoản đó có đang bị lưu dạng thô (không phải BCrypt) không.
 *
 * BẢN SỬA: thêm @AfterAll cleanupLeftovers() - LƯỚI AN TOÀN tự xóa MỌI tài khoản có
 * username bắt đầu bằng "crud_" còn sót lại trong /users, bất kể test nào ở trên đã
 * pass/fail/lỗi giữa chừng. Nhờ vậy dù một lần chạy bị treo ở loginAsAdmin hay bất kỳ
 * bước nào, lần chạy SAU vẫn tự dọn sạch, không tích tụ tài khoản qua nhiều lần chạy.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CrudUserUiTest extends BaseUiTest {

    static final String ADMIN_USER = System.getProperty("admin.username", "admin01");
    static final String ADMIN_PASS = System.getProperty("admin.password", "admin123");
    static final String NAME = "crud_" + System.currentTimeMillis();

    @BeforeEach
    void loginAsAdmin() {
        login(ADMIN_USER, ADMIN_PASS);
        waitUrlContains("/home");
    }

    private String rowText() {
        return driver.findElement(By.xpath("//tr[td[contains(normalize-space(.), '" + NAME + "')]]")).getText();
    }

    private String userIdFromRow() {
        WebElement row = driver.findElement(By.xpath("//tr[td[contains(normalize-space(.), '" + NAME + "')]]"));
        for (WebElement a : row.findElements(By.tagName("a"))) {
            Matcher m = Pattern.compile("id=(\\d+)").matcher(String.valueOf(a.getAttribute("href")));
            if (m.find()) return m.group(1);
        }
        fail("Không tìm thấy id người dùng trong dòng của " + NAME);
        return null;
    }

    @Test @Order(1) @DisplayName("[UI-USR-C] CREATE: admin tạo người dùng mới")
    void create() {
        open("/users?action=new");
        type("username", NAME);
        type("password", "Abc@12345");
        type("fullname", "Người Dùng CRUD");
        type("email", NAME + "@example.com");
        demoPause();
        submitForm("username", Map.of("action", "create"));
        waitUrlContains("/users");
        demoPause(1000);
        assertTrue(driver.getPageSource().contains(NAME));
    }

    @Test @Order(2) @DisplayName("[UI-USR-R] READ: người dùng mới hiện trong danh sách và trang chi tiết")
    void read() {
        open("/users");
        demoPause();
        assertTrue(rowText().contains(NAME));
        open("/users?action=detail&id=" + userIdFromRow());
        demoPause(1000);
        assertTrue(driver.getPageSource().contains(NAME));
    }

    @Test @Order(3) @DisplayName("[UI-USR-U] UPDATE: sửa họ tên")
    void update() {
        open("/users");
        String id = userIdFromRow();
        open("/users?action=edit&id=" + id);
        type("fullname", "Họ Tên Đã Sửa");
        demoPause();
        submitForm("username", Map.of("action", "update", "id", id));
        open("/users");
        demoPause(1000);
        assertTrue(driver.getPageSource().contains("Họ Tên Đã Sửa"));
    }

    @Test @Order(4) @DisplayName("[UI-USR-D] DELETE: xóa người dùng")
    void delete() {
        open("/users");
        String id = userIdFromRow();
        demoPause();
        ((JavascriptExecutor) driver).executeScript(
            "var f=document.createElement('form');f.method='post';f.action=arguments[0];"
          + "[['action','delete'],['id',arguments[1]]].forEach(function(p){var i=document.createElement('input');"
          + "i.type='hidden';i.name=p[0];i.value=p[1];f.appendChild(i);});document.body.appendChild(f);f.submit();",
            BASE + "/users", id);
        waitUrlContains("/users");
        open("/users");
        demoPause(1000);
        assertFalse(driver.getPageSource().contains(NAME));
    }

    /**
     * LƯỚI AN TOÀN: chạy sau khi TẤT CẢ test của class này xong (dù pass hay fail),
     * dùng một trình duyệt RIÊNG (vì @AfterAll là static, không dùng chung driver của từng test)
     * để đăng nhập admin, quét toàn bộ bảng /users, và xóa MỌI tài khoản có username
     * bắt đầu bằng "crud_" (không chỉ riêng tài khoản NAME của lần chạy này).
     * Nhờ vậy nếu một lần chạy trước bị treo giữa chừng và để sót tài khoản, lần chạy
     * sau cleanupLeftovers() này sẽ dọn luôn, không cần bạn tự chạy SQL tay nữa.
     */
    @AfterAll
    static void cleanupLeftovers() {
        if (!appIsUp()) return; // ứng dụng không chạy thì không dọn được, bỏ qua
        ChromeOptions o = new ChromeOptions();
        o.addArguments("--start-maximized", "--disable-notifications");
        if (HEADLESS) o.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        ChromeDriver d = new ChromeDriver(o);
        try {
            d.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
            d.get(BASE + "/login");
            d.findElement(By.name("username")).sendKeys(ADMIN_USER);
            d.findElement(By.name("password")).sendKeys(ADMIN_PASS);
            d.findElement(By.name("password")).submit();
            if (!d.getCurrentUrl().contains("/home")) {
                System.out.println("[cleanupLeftovers] Không đăng nhập được admin -> bỏ qua dọn dẹp.");
                return;
            }
            // Xóa từng tài khoản "crud_..." một, lặp lại vì sau mỗi lần xóa bảng thay đổi.
            for (int i = 0; i < 50; i++) { // chặn trên để tránh vòng lặp vô hạn nếu có lỗi
                d.get(BASE + "/users");
                List<WebElement> rows = d.findElements(
                    By.xpath("//tr[td[contains(normalize-space(.), 'crud_')]]"));
                if (rows.isEmpty()) break;
                WebElement row = rows.get(0);
                String id = null;
                for (WebElement a : row.findElements(By.tagName("a"))) {
                    Matcher m = Pattern.compile("id=(\\d+)").matcher(String.valueOf(a.getAttribute("href")));
                    if (m.find()) { id = m.group(1); break; }
                }
                if (id == null) break; // không tìm được id, dừng để tránh lặp vô ích
                ((JavascriptExecutor) d).executeScript(
                    "var f=document.createElement('form');f.method='post';f.action=arguments[0];"
                  + "[['action','delete'],['id',arguments[1]]].forEach(function(p){var i=document.createElement('input');"
                  + "i.type='hidden';i.name=p[0];i.value=p[1];f.appendChild(i);});document.body.appendChild(f);f.submit();",
                    BASE + "/users", id);
            }
        } catch (Exception e) {
            System.out.println("[cleanupLeftovers] Lỗi khi dọn dẹp, bỏ qua: " + e.getMessage());
        } finally {
            d.quit();
        }
    }
}
