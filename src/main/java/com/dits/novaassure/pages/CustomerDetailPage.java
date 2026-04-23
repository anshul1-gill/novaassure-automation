package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;

public class CustomerDetailPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By pageBody = By.tagName("body");

    public CustomerDetailPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
    }

    public void waitForLoaded(String customerName) throws InterruptedException {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("customer"),
                ExpectedConditions.textToBePresentInElementLocated(pageBody, customerName)));
        Thread.sleep(1500);
        System.out.println("Customer detail page loaded. URL: " + driver.getCurrentUrl());
    }

    public boolean containsText(String expectedText) {
        if (expectedText == null || expectedText.isBlank()) {
            return false;
        }
        String pageText = getNormalizedPageText();
        return pageText.contains(normalize(expectedText));
    }

    public boolean containsAnyText(String... expectedTexts) {
        if (expectedTexts == null || expectedTexts.length == 0) {
            return false;
        }
        for (String expectedText : expectedTexts) {
            if (containsText(expectedText)) {
                return true;
            }
        }
        return false;
    }

    public boolean containsExactVisibleText(String expectedText) {
        if (expectedText == null || expectedText.isBlank()) {
            return false;
        }

        By exactTextLocator = By.xpath("//*[normalize-space()=" + escapeXpathValue(expectedText) + "]");
        List<WebElement> matches = driver.findElements(exactTextLocator);
        for (WebElement match : matches) {
            try {
                if (match.isDisplayed()) {
                    return true;
                }
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private String getNormalizedPageText() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(pageBody));
        return normalize(driver.findElement(pageBody).getText());
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }

    private String escapeXpathValue(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }

        StringBuilder xpathValue = new StringBuilder("concat(");
        String[] parts = value.split("'");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                xpathValue.append(", \"'\", ");
            }
            xpathValue.append("'").append(parts[i]).append("'");
        }
        xpathValue.append(")");
        return xpathValue.toString();
    }
}
