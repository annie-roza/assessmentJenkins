package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;
import io.qameta.allure.*;

@Epic("User Inyerface Legal")
@Feature("Cookies Policy")
public class CookiesPolicyTests extends BaseTest {

    @Test
    @Story("Dismiss cookies banner")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that clicking 'Not really, no' dismisses the cookies banner.")
    public void dismissCookiesBanner() {
        CookieForm cookieForm = new MainPage().getCookieForm();
        Assert.assertTrue(cookieForm.state().waitForDisplayed(), "Cookies form should be displayed");
        cookieForm.clickAcceptCookiesBtn();
        Assert.assertTrue(cookieForm.state().waitForNotDisplayed(), "Cookies form should be hidden");
    }
}
