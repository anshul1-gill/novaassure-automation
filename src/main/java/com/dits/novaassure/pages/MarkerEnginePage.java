package com.dits.novaassure.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import com.dits.novaassure.utilities.WaitUtils;

public class MarkerEnginePage extends BasePage {

    // Unique field to track active class during execution for verification after refresh
    private String currentTrackingClass;

    // Locators
    private By btnSettings = By.xpath("//span[normalize-space()='Settings']");
    private By btnMarkerEngine = By.xpath("//span[normalize-space()='Marker Engine' or normalize-space()='Marker engine']");
    private By tableRows = By.xpath("//tbody/tr");
    private By shapesAccordion = By.xpath("//a[contains(@class,'p-accordion-header-link') and .//span[normalize-space()='Shapes']]");
    private By expandedShapesAccordion = By.xpath("//div[contains(@class,'p-accordion-tab-active')]//span[normalize-space()='Shapes']");
    private By iconsAccordion = By.xpath("//a[contains(@class,'p-accordion-header-link') and .//span[normalize-space()='Icons']]");
    private By expandedIconsAccordion = By.xpath("//div[contains(@class,'p-accordion-tab-active')]//span[normalize-space()='Icons']");
    private By cpButton = By.xpath("//app-colorpicker//button");
    private By btnApply = By.xpath("//button[@label='Apply']");
    private By btnClear = By.xpath("//button[@label='Clear']");
    private By previewLabel = By.xpath("//div[contains(@class,'marker-engine-preview-label')]");

    public MarkerEnginePage(WebDriver driver) {
        super(driver);
    }

    public void navigateToMarkerEngine() {
        WaitUtils.waitForElementClickable(driver, btnSettings, 10).click();
        WaitUtils.waitForElementClickable(driver, btnMarkerEngine, 10).click();
        // Wait until table is loaded/visible
        WaitUtils.waitForElementVisible(driver, tableRows, 15);
    }

    public List<String> getAllTrackingClasses() {
        WaitUtils.waitForElementVisible(driver, tableRows, 15);
        List<WebElement> rows = driver.findElements(tableRows);
        List<String> classes = new ArrayList<>();
        for (WebElement row : rows) {
            try {
                WebElement nameCell = row.findElement(By.xpath("./td[2]"));
                String text = nameCell.getText().trim();
                if (!text.isEmpty()) {
                    classes.add(text);
                }
            } catch (Exception e) {
                System.out.println("Error reading tracking class name: " + e.getMessage());
            }
        }
        return classes;
    }

    public void selectTrackingClassByIndex(int index) {
        WaitUtils.waitForElementVisible(driver, tableRows, 15);
        List<WebElement> rows = driver.findElements(tableRows);
        if (index >= 0 && index < rows.size()) {
            WebElement row = rows.get(index);
            WebElement checkbox = row.findElement(By.xpath(".//div[@role='checkbox']"));
            
            // Set current tracking class name for recovery
            try {
                this.currentTrackingClass = row.findElement(By.xpath("./td[2]")).getText().trim();
            } catch (Exception ignored) {}
            
            // We click it to select
            checkbox.click();
        } else {
            throw new IndexOutOfBoundsException("Invalid tracking class row index: " + index);
        }
    }

    public void selectTrackingClassByName(String trackingClass) {
        this.currentTrackingClass = trackingClass;
        By rowLocator = By.xpath("//tbody/tr[td[2][normalize-space()='" + trackingClass + "']]");
        WebElement row = WaitUtils.waitForElementVisible(driver, rowLocator, 10);
        WebElement cell = row.findElement(By.xpath("./td[2]"));
        WebElement checkbox = row.findElement(By.xpath(".//div[@role='checkbox']"));
        
        // 1. Click row cell to trigger row selection and load details into editor
        try {
            cell.click();
        } catch (Exception e) {
            jsClick(cell);
        }
        try {
            Thread.sleep(500);
        } catch (InterruptedException ignored) {}

        // 2. Click checkbox if it is not checked
        String ariaChecked = checkbox.getAttribute("aria-checked");
        String classAttr = checkbox.getAttribute("class");
        boolean isChecked = "true".equalsIgnoreCase(ariaChecked) 
                || (classAttr != null && (classAttr.contains("p-checkbox-checked") || classAttr.contains("p-highlight") || classAttr.contains("active")));
        
        if (!isChecked) {
            try {
                checkbox.click();
            } catch (Exception e) {
                jsClick(checkbox);
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {}
        }
    }

    public boolean isAccordionExpanded(String label) {
        try {
            By headerLoc = By.xpath("//span[normalize-space()='" + label + "']/ancestor::*[contains(@class,'p-accordion-header') or @role='tab' or contains(@class,'p-accordiontab')]");
            List<WebElement> elements = driver.findElements(headerLoc);
            for (WebElement el : elements) {
                String cls = el.getAttribute("class");
                String ariaExpanded = el.getAttribute("aria-expanded");
                if ("true".equalsIgnoreCase(ariaExpanded)) {
                    return true;
                }
                if (cls != null && (cls.contains("p-highlight") || cls.contains("p-accordiontab-active"))) {
                    return true;
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    public void openShapesAccordion() {
        if (!isAccordionExpanded("Shapes")) {
            WebElement el = driver.findElement(shapesAccordion);
            try {
                el.click();
            } catch (Exception e) {
                jsClick(el);
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {}
        }
    }

    public void selectShape(String shapeName) {
        openShapesAccordion();
        By shapeLocator = By.xpath("//div[@data-title='" + shapeName + "']");
        WebElement shapeEl = WaitUtils.waitForElementClickable(driver, shapeLocator, 10);
        try {
            shapeEl.click();
        } catch (Exception e) {
            jsClick(shapeEl);
        }
    }

    public boolean isShapeSelected(String shapeName) {
        openShapesAccordion();
        By selectedShapeLoc = By.xpath("//div[@data-title='" + shapeName + "' and contains(@class,'active')]");
        try {
            return WaitUtils.waitForElementVisible(driver, selectedShapeLoc, 5).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickApply() {
        WebElement btn = WaitUtils.waitForElementClickable(driver, btnApply, 10);
        try {
            btn.click();
        } catch (Exception e) {
            jsClick(btn);
        }
    }

    public boolean refreshAndVerifyPersistence(String shapeName) {
        driver.navigate().refresh();
        // Return back to marker engine page
        navigateToMarkerEngine();
        // Re-select row
        selectTrackingClassByName(currentTrackingClass);
        // Verify shape active
        return isShapeSelected(shapeName);
    }

    public void processAllTrackingClasses(String shapeName) {
        List<String> classes = getAllTrackingClasses();
        for (String className : classes) {
            try {
                selectTrackingClassByName(className);
                selectShape(shapeName);
                clickApply();
                refreshAndVerifyPersistence(shapeName);
            } catch (Exception e) {
                System.out.println("Failed processing class: " + className + " with error: " + e.getMessage());
            }
        }
    }

    public String getPreviewLabelText() {
        try {
            return WaitUtils.waitForElementVisible(driver, previewLabel, 5).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public void openIconsAccordion() {
        if (!isAccordionExpanded("Icons")) {
            WebElement el = driver.findElement(iconsAccordion);
            try {
                el.click();
            } catch (Exception e) {
                jsClick(el);
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {}
        }
    }

    public void selectIcon(String iconName) {
        openIconsAccordion();
        By iconLocator = By.xpath("//div[@data-title='" + iconName + "']");
        WebElement iconEl = WaitUtils.waitForElementClickable(driver, iconLocator, 10);
        try {
            iconEl.click();
        } catch (Exception e) {
            jsClick(iconEl);
        }
    }

    public boolean isIconSelected(String iconName) {
        openIconsAccordion();
        By selectedIconLoc = By.xpath("//div[@data-title='" + iconName + "' and contains(@class,'active')]");
        try {
            return WaitUtils.waitForElementVisible(driver, selectedIconLoc, 5).isDisplayed();
        } catch (Exception e) {
            System.out.println("isIconSelected failed for '" + iconName + "': " + e.getMessage());
            return false;
        }
    }

    public void selectPresetColor(String colorName) {
        WaitUtils.waitForElementClickable(driver, cpButton, 10).click();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException ignored) {}
        
        By colorLoc;
        switch(colorName.toLowerCase()) {
            case "red":
                colorLoc = By.xpath("(//p[contains(@class,'color-box')])[1]");
                break;
            case "green":
                colorLoc = By.xpath("(//p[contains(@class,'color-box')])[2]");
                break;
            case "blue":
                colorLoc = By.xpath("(//p[contains(@class,'color-box')])[3]");
                break;
            case "yellow":
                colorLoc = By.xpath("(//p[contains(@class,'color-box')])[4]");
                break;
            case "pink":
            case "magenta":
                colorLoc = By.xpath("(//p[contains(@class,'color-box')])[5]");
                break;
            default:
                throw new IllegalArgumentException("Unsupported preset color: " + colorName);
        }
        
        WaitUtils.waitForElementClickable(driver, colorLoc, 10).click();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException ignored) {}
    }

    public String getAppliedColorForTrackingClass(String className) {
        By rowLocator = By.xpath("//tbody/tr[td[2][normalize-space()='" + className + "']]");
        WebElement row = WaitUtils.waitForElementVisible(driver, rowLocator, 10);
        WebElement colorSpan = row.findElement(By.xpath(".//span[contains(@class,'color-indicator')]"));
        return colorSpan.getCssValue("background-color");
    }

    public String getAppliedMarkerForTrackingClass(String className) {
        By rowLocator = By.xpath("//tbody/tr[td[2][normalize-space()='" + className + "']]");
        WebElement row = WaitUtils.waitForElementVisible(driver, rowLocator, 10);
        WebElement markerCell = row.findElement(By.xpath("./td[3]"));
        return markerCell.getText().trim();
    }

    public void clickClear() {
        WebElement btn = WaitUtils.waitForElementClickable(driver, btnClear, 10);
        try {
            btn.click();
        } catch (Exception e) {
            jsClick(btn);
        }
        try {
            Thread.sleep(1000);
        } catch (InterruptedException ignored) {}
    }

    private void jsClick(WebElement element) {
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }
}
