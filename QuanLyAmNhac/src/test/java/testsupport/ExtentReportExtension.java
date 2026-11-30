package testsupport;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.util.Optional;

/** Sinh Extent Report (HTML). Tự nạp qua META-INF/services (autodetection). */
public class ExtentReportExtension implements BeforeEachCallback, TestWatcher {

    private static final ExtentReports EXTENT = init();
    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    private static ExtentReports init() {
        String dir = System.getProperty("extent.dir", "target/extent-report");
        ExtentSparkReporter spark = new ExtentSparkReporter(dir + "/index.html");
        spark.config().setReportName("MusicWeb – Báo cáo kiểm thử tự động");
        spark.config().setDocumentTitle("MusicWeb Test Report");
        ExtentReports e = new ExtentReports();
        e.attachReporter(spark);
        Runtime.getRuntime().addShutdownHook(new Thread(e::flush));
        return e;
    }

    @Override
    public void beforeEach(ExtensionContext ctx) {
        ExtentTest t = EXTENT.createTest(ctx.getDisplayName());
        ctx.getTags().forEach(t::assignCategory);
        CURRENT.set(t);
    }

    @Override public void testSuccessful(ExtensionContext ctx) { CURRENT.get().pass("Passed"); }

    @Override public void testFailed(ExtensionContext ctx, Throwable cause) { CURRENT.get().fail(cause); }

    @Override public void testAborted(ExtensionContext ctx, Throwable cause) { CURRENT.get().skip(cause); }

    @Override public void testDisabled(ExtensionContext ctx, Optional<String> reason) {
        EXTENT.createTest(ctx.getDisplayName()).skip(reason.orElse("Disabled"));
    }
}
