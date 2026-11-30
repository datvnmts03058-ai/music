package ui;

import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Duration;
import java.util.Map;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Lớp nền cho test Selenium. Ứng dụng phải đang chạy.
 * Cấu hình: -Dbase.url=http://localhost:8080/QuanLyAmNhac  -Dadmin.username=admin01  -Dadmin.password=...
 * Selenium 4 tự tải chromedriver (Selenium Manager), cần Chrome đã cài.
 *
 * Luôn mở Chrome thật (không headless) trừ khi truyền -Dheadless=true.
 * Gõ chữ chậm từng ký tự và dừng lại một nhịp sau mỗi thao tác để người xem kịp nhìn.
 * Chỉnh tốc độ: -Ddemo.pause.ms=1000 (mặc định 800ms), -Ddemo.type.delay.ms=50 (mặc định 45ms).
 * Chạy nhanh/ẩn như CI: -Ddemo.pause.ms=0 -Ddemo.type.delay.ms=0 -Dheadless=true
 */
@Tag("selenium")
abstract class BaseUiTest {

    protected static final String BASE = System.getProperty("base.url", "http://localhost:8080/QuanLyAmNhac");
    protected static final long DEMO_PAUSE_MS = Long.getLong("demo.pause.ms", 800);
    protected static final long TYPE_DELAY_MS = Long.getLong("demo.type.delay.ms", 45);
    protected static final boolean HEADLESS = Boolean.parseBoolean(System.getProperty("headless", "false"));

    /**
     * MỘT tài khoản test CỐ ĐỊNH dùng chung cho MỌI class test Selenium trong package này
     * (AuthUiTest, FeatureUiTest...). Không file nào được tự đặt username theo timestamp nữa.
     * Nhờ vậy dù bạn chạy bao nhiêu test, bao nhiêu lần, DB cũng chỉ có đúng 1 tài khoản này.
     */
    protected static final String TEST_USERNAME = System.getProperty("ui.test.username", "ui_test_fixed_01");
    protected static final String TEST_PASSWORD = "Test@123";

    protected WebDriver driver;
    protected WebDriverWait wait;

    static boolean appIsUp() {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(BASE + "/login").openConnection();
            c.setConnectTimeout(2000);
            c.setReadTimeout(4000);
            c.getResponseCode();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @BeforeEach
    void startBrowser() {
        Assumptions.assumeTrue(appIsUp(), "Ứng dụng chưa chạy tại " + BASE + " -> bỏ qua test Selenium");
        ChromeOptions o = new ChromeOptions();
        o.addArguments("--start-maximized");
        o.addArguments("--disable-notifications");
        o.addArguments("--window-size=1366,900");
        if (HEADLESS) {
            o.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        driver = new ChromeDriver(o);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void stopBrowser() {
        demoPause();
        if (driver != null) driver.quit();
    }

    protected void demoPause() {
        demoPause(DEMO_PAUSE_MS);
    }

    protected void demoPause(long ms) {
        if (ms <= 0) return;
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    protected void open(String path) {
        driver.get(BASE + path);
        demoPause();
    }

    protected void type(String name, String value) {
        WebElement e = driver.findElement(By.name(name));
        e.clear();
        if (TYPE_DELAY_MS <= 0) {
            e.sendKeys(value);
        } else {
            for (char c : value.toCharArray()) {
                e.sendKeys(String.valueOf(c));
                demoPause(TYPE_DELAY_MS);
            }
        }
        demoPause(200);
    }

    protected void submitForm(String fieldName, Map<String, String> hidden) {
        WebElement field = driver.findElement(By.name(fieldName));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        for (Map.Entry<String, String> h : hidden.entrySet()) {
            js.executeScript(
                "var f=arguments[0].form; var i=f.elements[arguments[1]];"
              + "if(!i){i=document.createElement('input');i.type='hidden';i.name=arguments[1];f.appendChild(i);}"
              + "i.value=arguments[2];", field, h.getKey(), h.getValue());
        }
        demoPause(300);
        field.submit();
        demoPause();
    }

    protected void login(String user, String pass) {
        open("/login");
        type("username", user);
        type("password", pass);
        demoPause(300);
        driver.findElement(By.name("password")).submit();
        demoPause();
    }

    protected void waitUrlContains(String part) {
        wait.until(ExpectedConditions.urlContains(part));
        demoPause(300);
    }

    /**
     * Đảm bảo tài khoản test CỐ ĐỊNH (TEST_USERNAME/TEST_PASSWORD) đã tồn tại và đang đăng nhập.
     * Thử đăng nhập trước; nếu được -> xong, không tạo gì thêm.
     * Chỉ khi đăng nhập thất bại (DB sạch, chưa từng có tài khoản này) mới đăng ký đúng 1 lần.
     * Gọi hàm này ở đầu mỗi test cần đăng nhập, thay vì tự ý đăng ký tài khoản riêng.
     */
    protected void ensureLoggedInWithTestAccount() {
        login(TEST_USERNAME, TEST_PASSWORD);
        if (driver.getCurrentUrl().contains("/home")) return;

        open("/register");
        type("username", TEST_USERNAME);
        type("password", TEST_PASSWORD);
        type("fullname", "Nguyễn Văn Selenium");
        type("email", TEST_USERNAME + "@example.com");
        demoPause();
        driver.findElement(By.name("username")).submit();
        waitUrlContains("/login");

        login(TEST_USERNAME, TEST_PASSWORD);
    }

    /** Kiểm tra trang hiện tại không phải trang lỗi 500 của Tomcat (dùng để phát hiện crash mà không cần biết trước nội dung JSP thật). */
    protected boolean isCrashPage() {
        String src = driver.getPageSource();
        return src.contains("Rapport d'exception") // Tomcat tiếng Pháp (thấy trong log của bạn)
            || src.contains("Exception Report")     // Tomcat tiếng Anh
            || src.contains("HTTP Status 500");
    }
}
