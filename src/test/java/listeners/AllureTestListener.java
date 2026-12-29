package listeners;

import aquality.selenium.browser.AqualityServices;
import io.qameta.allure.Allure;
import io.qameta.allure.listener.TestLifecycleListener;
import io.qameta.allure.model.Status;
import io.qameta.allure.model.TestResult;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Attaches a screenshot and the page HTML to every failed or broken test.
 * Allure finds this class through
 * src/test/resources/META-INF/services/io.qameta.allure.listener.TestLifecycleListener
 */
public class AllureTestListener implements TestLifecycleListener {

    /** Called by Allure after the test status is known, just before the test result is closed. */
    @Override
    public void beforeTestStop(TestResult result) {
        if (result.getStatus() != Status.FAILED && result.getStatus() != Status.BROKEN) {
            return;
        }

        if (!AqualityServices.isBrowserStarted()) {
            Allure.addAttachment("No Failure Screenshot", "Browser was not running when the test failed.");
            return;
        }

        // Two separate blocks: if the screenshot fails, the page source is still attempted.
        attachScreenshot();
        attachPageSource();
    }

    private void attachScreenshot() {
        try {
            byte[] screenshot = AqualityServices.getBrowser().getScreenshot();
            Allure.addAttachment("Failure Screenshot", "image/png",
                    new ByteArrayInputStream(screenshot), ".png");
        } catch (Exception e) {
            reportCaptureError("No Failure Screenshot", e);
        }
    }

    private void attachPageSource() {
        try {
            String pageSource = AqualityServices.getBrowser().getDriver().getPageSource();
            Allure.addAttachment("Failure Page Source", "text/html",
                    new ByteArrayInputStream(pageSource.getBytes(StandardCharsets.UTF_8)), ".html");
        } catch (Exception e) {
            reportCaptureError("No Failure Page Source", e);
        }
    }

    /** Puts the reason into the report itself, not only into the console. */
    private void reportCaptureError(String title, Exception e) {
        Allure.addAttachment(title, "Capture failed: " + e);
        AqualityServices.getLogger().warn(title + ": " + e.getMessage());
    }
}
