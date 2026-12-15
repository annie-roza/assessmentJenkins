package pages;

import aquality.selenium.elements.interfaces.IButton;
import aquality.selenium.forms.Form;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class CookieForm extends Form {
    private final IButton acceptCookiesBtn = getElementFactory().getButton(By.xpath("//button[normalize-space()='Not really, no']"), "Accept Cookies");

    CookieForm() {
        super(By.className("cookies"), "Cookie form");
    }

    @Step("Dismiss cookies banner by clicking Not really,no")
    public void clickAcceptCookiesBtn() {
        acceptCookiesBtn.clickAndWait();
    }
}
