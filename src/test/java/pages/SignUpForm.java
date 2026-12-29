package pages;

import aquality.selenium.browser.AqualityServices;
import aquality.selenium.elements.interfaces.IButton;
import aquality.selenium.elements.interfaces.ICheckBox;
import aquality.selenium.elements.interfaces.ILabel;
import aquality.selenium.elements.interfaces.ITextBox;
import aquality.selenium.forms.Form;
import constants.Domains;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class SignUpForm extends Form {
    private static final By PASSWORD_FIELD_LOC = By.cssSelector("input[placeholder='Choose Password']");
    private static final String DOMAIN_ITEM_LOC_TEMPLATE = "//div[contains(@class,'dropdown__list-item') and normalize-space(text())='%s']";
    private final ITextBox passwordField = getElementFactory().getTextBox(PASSWORD_FIELD_LOC, "Password field");
    private final ITextBox emailField = getElementFactory().getTextBox(By.cssSelector("input[placeholder='Your email']"), "Email field");
    private final ITextBox domainField = getElementFactory().getTextBox(By.cssSelector("input[placeholder='Domain']"), "Domain field");
    private final IButton domainDropdown = getElementFactory().getButton(
            By.cssSelector(".login-form .dropdown__opener"),
            "Domain dropdown"
    );
    private final IButton nextBtn = getElementFactory().getButton(By.xpath("//div[contains(@class,'login-form')]//a[text()='Next']"), "Next");
    private final ICheckBox acceptTermsConditionsCheckbox = getElementFactory().getCheckBox(By.cssSelector("label[for='accept-terms-conditions']"), "Accept Terms Conditions");
    private final ILabel pageIndicatorLabel = getElementFactory().getLabel(By.cssSelector("div.page-indicator"), "Page Indicator");

    SignUpForm() {
        super(PASSWORD_FIELD_LOC, "Sign Up form");
    }

    @Step("Enter password")
    public void typePassword(String password) {
        passwordField.clearAndType(password);
    }

    @Step("Enter email name")
    public void typeEmail(String email) {
        emailField.clearAndType(email);
    }

    @Step("Enter email domain")
    public void typeDomain(String domain) {
        domainField.clearAndType(domain);
    }

    @Step("Select email extension: {domain}")
    public void selectDomain(Domains domain) {
        domainDropdown.state().waitForDisplayed();
        domainDropdown.click();
        By optionLocator = By.xpath(
                DOMAIN_ITEM_LOC_TEMPLATE.formatted(domain.getDomain())
        );

        WebDriverWait wait = new WebDriverWait(
                AqualityServices.getBrowser().getDriver(),
                Duration.ofSeconds(10)
        );

        wait.until(ExpectedConditions.elementToBeClickable(optionLocator));

        getDomainDropdownItem(domain).click();
    }

    @Step("Accept Terms and Conditions")
    public void acceptTermsConditions() {
        acceptTermsConditionsCheckbox.click();
    }

    @Step("Click Next Button")
    public void clickNextBtn() {
        nextBtn.click();
    }

    @Step("Get page indicator text")
    public String getPageIndicatorText() {
        return pageIndicatorLabel.getText();
    }

    private IButton getDomainDropdownItem(Domains domain) {
        return getElementFactory().getButton(By.xpath(DOMAIN_ITEM_LOC_TEMPLATE.formatted(domain.getDomain())),
                "%s domain dropdown item".formatted(domain.getDomain()));
    }
}
