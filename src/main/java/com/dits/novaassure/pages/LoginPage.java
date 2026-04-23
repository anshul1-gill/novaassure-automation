package com.dits.novaassure.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

public class LoginPage {

    private WebDriver driver;
    private ElementUtils elementUtils;
    private WebDriverWait wait;
    private By inputEmail = By.xpath("//input[@type='email' or @name='email' or @id='email' or @placeholder='Email']");
    private By inputPassword = By.xpath("//input[@type='password' or @name='password' or @id='password']");
    private By btnLogin = By.xpath("//button[@type='submit' or contains(normalize-space(),'Login') or contains(normalize-space(),'Sign In')]");
    private By errorMessage = By.xpath("//*[contains(text(),'Invalid username and password')]");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
    }

    public DashboardPage doLogin(String email, String password) throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputEmail));
        elementUtils.doSendKeysWithClear(inputEmail, email);
        elementUtils.doSendKeysWithClear(inputPassword, password);
        elementUtils.safeClick(btnLogin);
        Thread.sleep(3000);
        return new DashboardPage(driver);
    }

    public void doInvalidLogin(String email, String password) throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inputEmail));
        elementUtils.doSendKeysWithClear(inputEmail, email);
        elementUtils.doSendKeysWithClear(inputPassword, password);
        elementUtils.safeClick(btnLogin);
        Thread.sleep(3000);
    }

    public boolean isErrorMessageDisplayed() {
        return elementUtils.isElementDisplayed(errorMessage);
    }

    public String getErrorMessageText() {
        return elementUtils.doGetText(errorMessage);
    }

    public void navigateToLoginPage(String url) {
        driver.get(url);
    }

    public String getPageTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
