package com.dits.novaassure.Settings;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.GeoFencesPage;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class GeoFencesAddTest extends BaseTest {

    private GeoFencesPage geoFencesPage;
    private String geoFenceName;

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

        // Step 3: Initialize Page Object
        geoFencesPage = new GeoFencesPage(driver);

        // Generate dynamic name
        geoFenceName = "AUTO-GEOFENCE-" + RandomDataGenerator.randomInt(1000, 9999);

        System.out.println("======= TEST DATA =======");
        System.out.println("GeoFence Name : " + geoFenceName);
        System.out.println("==========================");
    }

    @Test(priority = 1, description = "Navigate to Geo Fences and create a new circle geofence")
    public void testAddGeoFence() throws InterruptedException {
        // Navigate to the Geo Fences page under Settings
        geoFencesPage.navigateToGeoFences();
        
        // Click Action Button to add a new geofence
        geoFencesPage.clickAddGeoFenceAction();
        
        // Enter the Geofence Name
        geoFencesPage.enterName(geoFenceName);
        
        // Enter the geofence address location
        geoFencesPage.enterAddress("California, USA");
        
        // Select Color via Color Picker
        geoFencesPage.selectColor("blue");
        
        // Draw the circle geofence on the map (enables the Save button)
        geoFencesPage.drawCircleOnMap();
        
        // Save the Geofence
        geoFencesPage.clickSave();
        
        // Verify the Geofence is successfully created and present in the listing table
        boolean isCreated = geoFencesPage.isGeoFenceCreated(geoFenceName);
        Assert.assertTrue(isCreated, "Failed to find the newly created GeoFence '" + geoFenceName + "' in the listing!");
        System.out.println("Successfully created and verified GeoFence: " + geoFenceName);
    }
}
