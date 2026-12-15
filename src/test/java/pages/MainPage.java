package pages;

import aquality.selenium.elements.interfaces.ILabel;
import aquality.selenium.forms.Form;
import io.qameta.allure.Step;
import aquality.selenium.browser.AqualityServices;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import org.openqa.selenium.By;

public class MainPage extends Form {
    private final ILabel timerLabel = getElementFactory().getLabel(By.cssSelector("div.timer--white"), "Timer");

    private SignUpForm signUpForm;
    private InterestsForm interestsForm;
    private CookieForm cookieForm;

    public MainPage() {
        super(By.cssSelector("div.timer--white"), "Main page");
    }

    @Step("Read session timer value")
    public String getTimerValue() {
        return timerLabel.getText();
    }

    public SignUpForm getSignUpForm() {
        if (signUpForm == null) {
            signUpForm = new SignUpForm();
        }
        return signUpForm;
    }

    public InterestsForm getInterestsForm() {
        if (interestsForm == null) {
            interestsForm = new InterestsForm();
        }
        return interestsForm;
    }

    public CookieForm getCookieForm() {
        if (cookieForm == null) {
            cookieForm = new CookieForm();
        }
        return cookieForm;
    }

    @Step("Wait for session timer to reach initial value")
    public boolean waitForInitialTimerValue() {
        WebDriverWait wait = new WebDriverWait(
                AqualityServices.getBrowser().getDriver(),
                Duration.ofSeconds(5)
        );

        return wait.until(driver -> "00:00:00".equals(getTimerValue()));
    }

    @Step("Wait for timer to display HH:MM:SS format")
    public boolean waitForTimerFormat() {
        WebDriverWait wait = new WebDriverWait(
                AqualityServices.getBrowser().getDriver(),
                Duration.ofSeconds(5)
        );

        return wait.until(driver ->
                getTimerValue().matches("\\d{2}:\\d{2}:\\d{2}")
        );
    }

    @Step("Wait for timer value to increment")
    public boolean waitForTimerIncrement(String initialValue) {
        WebDriverWait wait = new WebDriverWait(
                AqualityServices.getBrowser().getDriver(),
                Duration.ofSeconds(5)
        );

        return wait.until(driver ->
                !initialValue.equals(getTimerValue())
        );
    }
}
