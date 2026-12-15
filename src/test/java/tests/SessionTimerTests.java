package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.MainPage;
import io.qameta.allure.*;

@Epic("User Inyerface Game Flow")
@Feature("Session Timer")
public class SessionTimerTests extends BaseTest {

    @Test
    @Story("Timer initialization")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the session timer displays HH:MM:SS and increments every second.")
    public void checkTimerInitialValue() {
        MainPage mainPage = new MainPage();

        Assert.assertTrue(
                mainPage.state().waitForDisplayed(),
                "Main page should be displayed"
        );

        Assert.assertTrue(
                mainPage.waitForTimerFormat(),
                "Timer should display HH:MM:SS format"
        );

        String initialTimerValue = mainPage.getTimerValue();

        Assert.assertTrue(
                mainPage.waitForTimerIncrement(initialTimerValue),
                "Timer should increment after initialization"
        );
    }
}
