package com.dits.novaassure.Settings;

import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.WebElement;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.MarkerEnginePage;

public class MarkerEngineTest extends BaseTest {

        private MarkerEnginePage markerEnginePage;

        @BeforeClass
        public void setUp() throws InterruptedException {
                // Step 1: Login with valid credentials
                String email = prop.getProperty("email").trim();
                String password = prop.getProperty("password").trim();
                dashboardPage = loginPage.doLogin(email, password);
                Thread.sleep(3000);
                System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

                // Step 2: Ensure we are on Customer side
                dashboardPage.switchToCustomer();
                Thread.sleep(2000);

                // Step 3: Initialize Marker Engine Page Object
                markerEnginePage = new MarkerEnginePage(driver);
        }

        @Test(priority = 1, description = "Verify marker engine configuration for shape and icon for minimum 3 tracking classes")
        public void testMarkerEngineFlow() throws InterruptedException {
                // 1. Navigate to Marker Engine Page
                markerEnginePage.navigateToMarkerEngine();
                Thread.sleep(2000);

                // 2. Read tracking class names dynamically
                List<String> classes = markerEnginePage.getAllTrackingClasses();
                Assert.assertTrue(classes.size() >= 3, "Marker Engine table has less than 3 tracking classes!");
                System.out.println("Executing Marker Engine flow for tracking classes: " + classes.subList(0, 3));

                for (int i = 0; i < 3; i++) {
                        String trackingClass = classes.get(i);
                        System.out.println("------ Row " + (i + 1) + " / 3: " + trackingClass + " ------");

                        // 3. Select the tracking class row
                        markerEnginePage.selectTrackingClassByName(trackingClass);
                        Thread.sleep(1000);

                        // 4. Select the shape: Triangle
                        String targetShape = "Triangle";
                        markerEnginePage.selectShape(targetShape);
                        Assert.assertTrue(markerEnginePage.isShapeSelected(targetShape),
                                        "Shape '" + targetShape + "' did not become active for class: "
                                                        + trackingClass);

                        // 5. Select Green color preset
                        markerEnginePage.selectPresetColor("green");

                        // 6. Click Apply
                        markerEnginePage.clickApply();
                        System.out.println("Applied shape 'Triangle' and color 'green' to class: " + trackingClass
                                        + ". Refreshing to verify...");
                        Thread.sleep(2000);

                        // 7. Refresh page and verify persistence of green Triangle
                        driver.navigate().refresh();
                        Thread.sleep(2000);
                        markerEnginePage.navigateToMarkerEngine();

                        // Re-select row
                        markerEnginePage.selectTrackingClassByName(trackingClass);
                        Thread.sleep(1000);

                        // Assert shape is selected and color is correct
                        Assert.assertTrue(markerEnginePage.isShapeSelected(targetShape),
                                        "Shape 'Triangle' did not persist after refresh for class: " + trackingClass);

                        String persistedShapeMarker = markerEnginePage.getAppliedMarkerForTrackingClass(trackingClass);
                        Assert.assertEquals(persistedShapeMarker.toLowerCase(), targetShape.toLowerCase(),
                                        "Marker text in table did not match expected shape for class: "
                                                        + trackingClass);

                        String persistedShapeColor = markerEnginePage.getAppliedColorForTrackingClass(trackingClass);
                        System.out.println("Persisted shape color: " + persistedShapeColor);
                        Assert.assertTrue(
                                        persistedShapeColor.contains("0, 255, 0")
                                                        || persistedShapeColor.contains("0,255,0"),
                                        "Persisted color was not green. Got: " + persistedShapeColor + " for class: "
                                                        + trackingClass);
                        System.out.println("Shape Triangle (Green) persisted successfully for class: " + trackingClass);

                        // 8. Clear previous selections and select Bin icon from Icons accordion
                        markerEnginePage.clickClear();
                        markerEnginePage.selectTrackingClassByName(trackingClass);
                        Thread.sleep(1000);
                        String targetIcon = "Bin";
                        markerEnginePage.selectIcon(targetIcon);
                        Assert.assertTrue(markerEnginePage.isIconSelected(targetIcon),
                                        "Icon '" + targetIcon + "' did not become active for class: " + trackingClass);

                        // 9. Select Red color preset
                        markerEnginePage.selectPresetColor("red");

                        // 10. Click Apply
                        markerEnginePage.clickApply();
                        System.out.println("Applied icon 'Bin' and color 'red' to class: " + trackingClass
                                        + ". Refreshing to verify...");
                        Thread.sleep(2000);

                        // 11. Refresh page and verify persistence of red Bin icon
                        driver.navigate().refresh();
                        Thread.sleep(2000);
                        markerEnginePage.navigateToMarkerEngine();

                        // Re-select row
                        markerEnginePage.selectTrackingClassByName(trackingClass);
                        Thread.sleep(1000);

                        // Assert icon is selected and color is correct
                        Assert.assertTrue(markerEnginePage.isIconSelected(targetIcon),
                                        "Icon 'Bin' did not persist after refresh for class: " + trackingClass);

                        String persistedIconMarker = markerEnginePage.getAppliedMarkerForTrackingClass(trackingClass);
                        Assert.assertEquals(persistedIconMarker.toLowerCase(), "bin",
                                        "Marker text in table did not match 'bin' for class: " + trackingClass);

                        String persistedIconColor = markerEnginePage.getAppliedColorForTrackingClass(trackingClass);
                        System.out.println("Persisted icon color: " + persistedIconColor);
                        Assert.assertTrue(
                                        persistedIconColor.contains("255, 0, 0")
                                                        || persistedIconColor.contains("255,0,0"),
                                        "Persisted color was not red. Got: " + persistedIconColor + " for class: "
                                                        + trackingClass);
                        System.out.println("Icon Bin (Red) persisted successfully for class: " + trackingClass);
                }

                captureAndLogPagePerformance("Marker Engine Flow (3 Classes)");
        }
}
