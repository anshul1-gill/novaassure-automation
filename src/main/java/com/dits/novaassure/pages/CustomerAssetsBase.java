package com.dits.novaassure.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;
import com.dits.novaassure.utilities.ElementUtils;

abstract class CustomerAssetsBase {

    protected final WebDriver driver;
    protected final ElementUtils elementUtils;
    protected final WebDriverWait wait;
    protected final WebDriverWait shortWait;

    protected CustomerAssetsBase(WebDriver driver) {
        this.driver = driver;
        this.elementUtils = new ElementUtils(driver);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(Constants.SHORT_WAIT));
    }

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    protected boolean isChecked(WebElement checkboxBox) {
        try {
            if ("true".equalsIgnoreCase(checkboxBox.getAttribute("aria-checked"))) {
                return true;
            }
            String cls = checkboxBox.getAttribute("class");
            return cls != null && cls.contains("p-highlight");
        } catch (Exception e) {
            return false;
        }
    }

    protected WebElement waitUntilChildVisible(WebElement parent, By childLocator) {
        return wait.until(driver -> {
            try {
                List<WebElement> found = parent.findElements(childLocator);
                for (WebElement el : found) {
                    try {
                        if (el.isDisplayed()) {
                            return el;
                        }
                    } catch (StaleElementReferenceException ignored) {
                    }
                }
                return null;
            } catch (StaleElementReferenceException e) {
                return null;
            }
        });
    }

    protected WebElement waitUntilChildVisible(WebElement parent, By childLocator, String errorMessage) {
        return waitUntilChildVisible(parent, childLocator);
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(driver -> findFirstVisible(null, locator));
    }

    protected WebElement waitForVisible(By locator, String errorMessage) {
        return waitForVisible(locator);
    }

    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected WebElement findFirstVisible(WebElement context, By locator) {
        List<WebElement> elements = (context != null) ? context.findElements(locator) : driver.findElements(locator);
        for (WebElement el : elements) {
            try {
                if (el.isDisplayed()) {
                    return el;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }
        return null;
    }

    protected boolean isVisible(By locator) {
        try {
            return driver.findElements(locator).stream().anyMatch(el -> {
                try {
                    return el.isDisplayed();
                } catch (Exception e) {
                    return false;
                }
            });
        } catch (Exception e) {
            return false;
        }
    }

    protected void waitForVisibleIfPresent(By locator) {
        if (isVisible(locator)) {
            waitForVisible(locator);
        }
    }

    protected String xpathStr(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }
        StringBuilder sb = new StringBuilder("concat(");
        String[] parts = value.split("'", -1);
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                sb.append(",\"'\",");
            }
            sb.append("'").append(parts[i]).append("'");
        }
        return sb.append(")").toString();
    }

    protected void sleep(long ms) throws InterruptedException {
        Thread.sleep(ms);
    }

    protected void log(String message) {
        System.out.println("[CustomerAssets] " + message);
    }
}
