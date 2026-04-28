package com.dits.novaassure.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

public class TrackingPage {

    private final WebDriver driver;
    private final ElementUtils elementUtils;
    private final WebDriverWait wait;

    private final By lnkTracking = By.xpath("//a[.//span[normalize-space()='Tracking']]");

    private final By btnFilter = By.xpath(
            "//button[.//i[contains(@class,'pi') and contains(@class,'pi-filter')]]"
                    + " | //a[.//i[contains(@class,'pi') and contains(@class,'pi-filter')]]"
                    + " | //i[contains(@class,'pi') and contains(@class,'pi-filter')]");

    private final By filterPanelTitle = By.xpath("//span[contains(text(),'Filter assets by')]");

    public TrackingPage(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
    }

    public void openTrackingFromSidebar() throws InterruptedException {
        elementUtils.waitForDocumentReady();
        elementUtils.safeClick(lnkTracking);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/tracking"),
                ExpectedConditions.presenceOfElementLocated(btnFilter)));
        Thread.sleep(500);
        elementUtils.waitForDocumentReady();
    }

    public void openFilters() throws InterruptedException {
        elementUtils.safeClick(btnFilter);
        wait.until(ExpectedConditions.visibilityOfElementLocated(filterPanelTitle));
        Thread.sleep(250);
    }
}

