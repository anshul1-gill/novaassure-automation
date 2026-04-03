package com.dits.novaassure.utilities;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class ElementUtils {

    private WebDriver driver;
    private WebDriverWait wait;

    public ElementUtils(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // Click with explicit wait
    public void safeClick(By locator) {
        try {
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            scrollToElement(element);
            element.click();
        } catch (Exception e) {
            // Fallback: JS click
            try {
                WebElement element = driver.findElement(locator);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
            } catch (Exception ex) {
                System.out.println("safeClick failed for: " + locator + " — " + ex.getMessage());
            }
        }
    }

    // Clear field and type text
    public void doSendKeysWithClear(By locator, String text) {
        if (text == null || text.isEmpty()) return;
        try {
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            scrollToElement(element);
            element.clear();
            element.sendKeys(text);
        } catch (Exception e) {
            System.out.println("doSendKeysWithClear failed for: " + locator + " — " + e.getMessage());
        }
    }

    // Send keys (no clear)
    public void doSendKeys(By locator, String text) {
        if (text == null || text.isEmpty()) return;
        try {
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            element.sendKeys(text);
        } catch (Exception e) {
            System.out.println("doSendKeys failed for: " + locator + " — " + e.getMessage());
        }
    }

    // Send keys with Enter
    public void sendKeysWithEnter(By locator, String text) {
        if (text == null) return;
        try {
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            element.clear();
            element.sendKeys(text);
            element.sendKeys(Keys.ENTER);
        } catch (Exception e) {
            System.out.println("sendKeysWithEnter failed for: " + locator + " — " + e.getMessage());
        }
    }

    // Get text from element
    public String doGetText(By locator) {
        try {
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return element.getText().trim();
        } catch (Exception e) {
            System.out.println("doGetText failed for: " + locator + " — " + e.getMessage());
            return "";
        }
    }

    // Check if element is displayed
    public boolean isElementDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // Wait for element visibility
    public WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // Wait for element to be clickable
    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    // Scroll to element
    public void scrollToElement(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center'});", element);
        } catch (Exception e) {
            // ignore
        }
    }

    // Scroll to element by locator
    public void scrollToElement(By locator) {
        try {
            WebElement element = driver.findElement(locator);
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center'});", element);
        } catch (Exception e) {
            System.out.println("scrollToElement failed: " + e.getMessage());
        }
    }

    // Click a WebElement directly
    public void doClickWeBElement(WebElement element) {
        try {
            scrollToElement(element);
            element.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    // Press Escape key
    public void pressEscapeKey() {
        try {
            new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        } catch (Exception e) {
            System.out.println("pressEscapeKey failed: " + e.getMessage());
        }
    }

    // Press Tab key
    public void pressTabKey() {
        try {
            new Actions(driver).sendKeys(Keys.TAB).perform();
        } catch (Exception e) {
            System.out.println("pressTabKey failed: " + e.getMessage());
        }
    }

    // Select date in Ant Design DatePicker
    public void selectDateInAntPicker(By pickerLocator, String dateMMddYYYY) {
        try {
            WebElement picker = wait.until(ExpectedConditions.elementToBeClickable(pickerLocator));
            picker.click();
            picker.clear();
            picker.sendKeys(dateMMddYYYY);
            picker.sendKeys(Keys.ENTER);
            Thread.sleep(500);
        } catch (Exception e) {
            System.out.println("selectDateInAntPicker failed: " + e.getMessage());
        }
    }

    // Find all elements
    public List<WebElement> findElements(By locator) {
        return driver.findElements(locator);
    }
}
