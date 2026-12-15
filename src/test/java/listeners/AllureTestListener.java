package listeners;

import aquality.selenium.browser.AqualityServices;
import io.qameta.allure.Allure;
import io.qameta.allure.listener.TestLifecycleListener;
import io.qameta.allure.model.TestResult;
import io.qameta.allure.model.Status;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class AllureTestListener implements TestLifecycleListener {

    @Override
    public void beforeTestStop(TestResult result) {

        if (result.getStatus() != Status.FAILED
                && result.getStatus() != Status.BROKEN) {
            return;
        }

        if (!AqualityServices.isBrowserStarted()) {
            return;
        }

        try {
            byte[] screenshot =
                    AqualityServices.getBrowser().getScreenshot();

            Allure.addAttachment(
                    "Failure Screenshot",
                    "image/png",
                    new ByteArrayInputStream(screenshot),
                    ".png"
            );

            String pageSource =
                    AqualityServices.getBrowser().getDriver().getPageSource();

            Allure.addAttachment(
                    "Failure Page Source",
                    "text/html",
                    new ByteArrayInputStream(
                            pageSource.getBytes(StandardCharsets.UTF_8)
                    ),
                    ".html"
            );

            System.out.println("Failure attachments added to Allure.");

        } catch (Exception e) {
            System.out.println("Failed to capture failure attachments.");
            e.printStackTrace();
        }
    }
}