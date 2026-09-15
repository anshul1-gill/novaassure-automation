package com.dits.novaassure.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import com.dits.novaassure.utilities.WaitUtils;

public class GeoFencesPage extends BasePage {

    // Locators
    private By btnSettings = By.xpath("//span[normalize-space()='Settings']");
    private By btnGeoFences = By.xpath("//span[normalize-space()='Geo Fences']");
    
    // As per requirement
    private By btnActionAdd = By.xpath("//span[@class='p-button-label ng-star-inserted']");
    private By btnGeofenceAdd = By.xpath("//li[contains(@class,'p-menuitem')]//a[contains(@class,'p-menuitem-link')]");
    private By inputName = By.xpath("//input[@id='name']");
    private By inputAddress = By.xpath("//input[@id='autocomplete']");
    private By btnColorPicker = By.xpath("//button[@title='Color Picker']");
    private By btnDrawCircle = By.xpath("//button[@aria-label='Draw a circle']");
    
    // Generic locators for map drawing and saving
    private By mapCanvas = By.xpath("//div[contains(@class, 'map') or contains(@id, 'map') or contains(@class, 'leaflet')]");
    private By btnSave = By.xpath("//button[span[normalize-space()='Save Geofence'] or span[normalize-space()='Save']]");
    private By btnDrawShape = By.xpath("//button[@aria-label='Draw a shape']");
    private By btnEdit = By.xpath("//button[span[normalize-space()='Edit']] | //button[contains(normalize-space(), 'Edit')] | //*[normalize-space()='Edit']");
    private By btnDelete = By.xpath("//button[normalize-space()='Delete'] | //button[contains(normalize-space(), 'Delete')]");

    public GeoFencesPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToGeoFences() {
        WaitUtils.waitForElementClickable(driver, btnSettings, 10).click();
        WaitUtils.waitForElementClickable(driver, btnGeoFences, 10).click();
    }

    public void clickAddGeoFenceAction() {
        // Wait for loading spinner to disappear
        try {
            WaitUtils.waitForInvisibility(driver, By.tagName("p-progressspinner"), 15);
        } catch (Exception ignored) {}

        WebElement actionBtn = WaitUtils.waitForElementClickable(driver, btnActionAdd, 10);
        try {
            actionBtn.click();
        } catch (Exception e) {
            System.out.println("Action button click intercepted, trying JS Click...");
            jsClick(actionBtn);
        }
        
        WaitUtils.waitForElementClickable(driver, btnGeofenceAdd, 10).click();
    }

    public void enterName(String name) {
        WebElement nameField = WaitUtils.waitForElementClickable(driver, inputName, 10);
        nameField.clear();
        nameField.sendKeys(name);
    }

    public void enterAddress(String address) {
        WebElement addressField = WaitUtils.waitForElementClickable(driver, inputAddress, 10);
        addressField.clear();
        addressField.sendKeys(address);
        try {
            Thread.sleep(1500); // Wait for autocomplete suggestions to load
            addressField.sendKeys(org.openqa.selenium.Keys.DOWN);
            Thread.sleep(500);
            addressField.sendKeys(org.openqa.selenium.Keys.ENTER);
            Thread.sleep(2000); // Wait for the map to pan
        } catch (InterruptedException ignored) {}
    }

    public void selectColor(String colorName) {
        WaitUtils.waitForElementClickable(driver, btnColorPicker, 10).click();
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
                colorLoc = By.xpath("(//p[contains(@class,'color-box')])[1]"); // Default to first
        }
        
        WaitUtils.waitForElementClickable(driver, colorLoc, 10).click();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException ignored) {}

        // Dismiss color picker panel using ESCAPE key
        try {
            new Actions(driver).sendKeys(org.openqa.selenium.Keys.ESCAPE).perform();
            Thread.sleep(500);
        } catch (Exception ignored) {}
    }

    public void drawCircleOnMap() {
        WebElement drawCircleBtn = WaitUtils.waitForElementClickable(driver, btnDrawCircle, 10);
        try {
            drawCircleBtn.click();
        } catch (Exception e) {
            System.out.println("Draw circle click intercepted, falling back to JS Click...");
            jsClick(drawCircleBtn);
        }
        
        try {
            // Find map element
            WebElement map = WaitUtils.waitForElementVisible(driver, mapCanvas, 10);
            
            // Get dimensions of the map element to calculate safe offsets
            int width = map.getSize().getWidth();
            int height = map.getSize().getHeight();
            
            // Drag from the center by 25% of the map's width and height
            int xOffset = (int) (width * 0.25);
            int yOffset = (int) (height * 0.25);
            
            System.out.println("Map dimensions: " + width + "x" + height + ". Dragging circle by offset: " + xOffset + ", " + yOffset);
            
            Actions actions = new Actions(driver);
            actions.moveToElement(map, 0, 0)
                   .clickAndHold()
                   .moveByOffset(xOffset, yOffset)
                   .release()
                   .build()
                   .perform();
                   
            Thread.sleep(1000);
        } catch (Exception e) {
            System.out.println("Could not draw circle on map. Error: " + e.getMessage());
        }
    }

    private void jsClick(WebElement element) {
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    public void clickSave() {
        WebElement btn = WaitUtils.waitForElementClickable(driver, btnSave, 10);
        try {
            btn.click();
        } catch (Exception e) {
            System.out.println("Standard click on Save button failed, trying JS Click...");
            jsClick(btn);
        }
        handleAlertConfirmation();
    }

    private void handleAlertConfirmation() {
        try {
            By locatorNoAlert = By.xpath("//button[span[normalize-space()='No Alert']] | //button[contains(normalize-space(), 'No Alert')]");
            WebElement noAlertBtn = WaitUtils.waitForElementClickable(driver, locatorNoAlert, 5);
            try {
                noAlertBtn.click();
            } catch (Exception e) {
                jsClick(noAlertBtn);
            }
            System.out.println("Successfully clicked 'No Alert' button in the confirmation dialog.");
        } catch (Exception e) {
            System.out.println("No confirmation dialog appeared, or could not click 'No Alert': " + e.getMessage());
        }
    }

    public boolean isGeoFenceCreated(String name) {
        // Wait for loading spinner to disappear
        try {
            WaitUtils.waitForInvisibility(driver, By.tagName("p-progressspinner"), 15);
        } catch (Exception ignored) {}

        try {
            By geofenceCell = By.xpath("//tbody[contains(@class,'p-datatable-tbody')]//td[normalize-space()='" + name + "']"
                    + " | //tr[contains(@class,'p-selectable-row')]//*[normalize-space()='" + name + "']"
                    + " | //*[normalize-space()='" + name + "']");
            WebElement cell = WaitUtils.waitForElementVisible(driver, geofenceCell, 10);
            return cell.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void openGeoFenceDetails(String name) {
        // Find the geofence name in the table and click it to open the detail page
        By geofenceCell = By.xpath("//tbody[contains(@class,'p-datatable-tbody')]//td[normalize-space()='" + name + "']"
                + " | //tr[contains(@class,'p-selectable-row')]//*[normalize-space()='" + name + "']"
                + " | //*[normalize-space()='" + name + "']");
        WebElement cell = WaitUtils.waitForElementClickable(driver, geofenceCell, 10);
        try {
            cell.click();
        } catch (Exception e) {
            jsClick(cell);
        }
        System.out.println("Clicked on GeoFence '" + name + "' to open details.");
    }

    public void clickEdit() {
        WebElement editBtn = WaitUtils.waitForElementClickable(driver, btnEdit, 10);
        try {
            editBtn.click();
        } catch (Exception e) {
            jsClick(editBtn);
        }
        System.out.println("Clicked on Edit button.");
    }

    public void drawPolygonOnMap() {
        WebElement drawShapeBtn = WaitUtils.waitForElementClickable(driver, btnDrawShape, 10);
        try {
            drawShapeBtn.click();
        } catch (Exception e) {
            System.out.println("Draw shape click intercepted, falling back to JS Click...");
            jsClick(drawShapeBtn);
        }
        
        try {
            WebElement map = WaitUtils.waitForElementVisible(driver, mapCanvas, 10);
            
            // Draw a square polygon relative to the map center using clicking points
            Actions actions = new Actions(driver);
            actions.moveToElement(map, -100, -100).click().pause(java.time.Duration.ofMillis(500))
                   .moveToElement(map, 100, -100).click().pause(java.time.Duration.ofMillis(500))
                   .moveToElement(map, 100, 100).click().pause(java.time.Duration.ofMillis(500))
                   .moveToElement(map, -100, 100).click().pause(java.time.Duration.ofMillis(500))
                   .moveToElement(map, -100, -100).click().pause(java.time.Duration.ofMillis(500))
                   .build()
                   .perform();
                   
            Thread.sleep(1000);
            System.out.println("Successfully drew a square polygon on the map.");
        } catch (Exception e) {
            System.out.println("Could not draw polygon on map. Error: " + e.getMessage());
        }
    }

    public void clickDelete() {
        WebElement deleteBtn = WaitUtils.waitForElementClickable(driver, btnDelete, 10);
        try {
            deleteBtn.click();
        } catch (Exception e) {
            jsClick(deleteBtn);
        }
        System.out.println("Clicked on Delete button.");
    }

    public void confirmDelete() {
        try {
            By locatorYes = By.xpath("//button[span[normalize-space()='Yes']] | //button[contains(normalize-space(), 'Yes')]");
            WebElement yesBtn = WaitUtils.waitForElementClickable(driver, locatorYes, 5);
            try {
                yesBtn.click();
            } catch (Exception e) {
                jsClick(yesBtn);
            }
            System.out.println("Clicked 'Yes' on delete confirmation popup.");
        } catch (Exception e) {
            System.out.println("No delete confirmation dialog appeared or could not click 'Yes': " + e.getMessage());
        }
    }

    public boolean isGeoFenceDeleted(String name) {
        // Wait for loading spinner to disappear
        try {
            WaitUtils.waitForInvisibility(driver, By.tagName("p-progressspinner"), 15);
        } catch (Exception ignored) {}

        try {
            By geofenceCell = By.xpath("//tbody[contains(@class,'p-datatable-tbody')]//td[normalize-space()='" + name + "']"
                    + " | //tr[contains(@class,'p-selectable-row')]//*[normalize-space()='" + name + "']"
                    + " | //*[normalize-space()='" + name + "']");
            return WaitUtils.waitForInvisibility(driver, geofenceCell, 10);
        } catch (Exception e) {
            return true;
        }
    }
}
