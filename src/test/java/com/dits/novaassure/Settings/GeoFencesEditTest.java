package com.dits.novaassure.Settings;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.GeoFencesPage;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class GeoFencesEditTest extends BaseTest {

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

    @Test(priority = 1, description = "Create a geofence and edit its shape to a square polygon")
    public void testEditGeoFence() throws InterruptedException {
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
        
        // Draw circle geofence on map
        geoFencesPage.drawCircleOnMap();
        
        // Save the Geofence
        geoFencesPage.clickSave();
        
        // Verify creation
        boolean isCreated = geoFencesPage.isGeoFenceCreated(geoFenceName);
        Assert.assertTrue(isCreated, "Failed to create geofence before editing!");
        
        // Open the detail page of the Geofence we just added
        geoFencesPage.openGeoFenceDetails(geoFenceName);
        
        // Click on the edit button
        geoFencesPage.clickEdit();
        
        // Draw a square polygon through pointers
        geoFencesPage.drawPolygonOnMap();
        
        // Save the updated Geofence
        geoFencesPage.clickSave();
        
        // Verify the Geofence is successfully updated and visible in the listing table
        boolean isUpdated = geoFencesPage.isGeoFenceCreated(geoFenceName);
        Assert.assertTrue(isUpdated, "Failed to find the updated GeoFence '" + geoFenceName + "' in the listing!");
        System.out.println("Successfully updated and verified GeoFence: " + geoFenceName);
    }

    @Test(priority = 2, dependsOnMethods = {"testEditGeoFence"}, description = "Delete the updated geofence and verify deletion")
    public void testDeleteGeoFence() throws InterruptedException {
        // Step 1: Open the detail page of the Geofence
        geoFencesPage.openGeoFenceDetails(geoFenceName);
        
        // Step 2: Click on the Delete button
        geoFencesPage.clickDelete();
        
        // Step 3: Confirm the delete action
        geoFencesPage.confirmDelete();
        
        // Step 4: Verify the Geofence is successfully deleted and no longer visible in the listing
        boolean isDeleted = geoFencesPage.isGeoFenceDeleted(geoFenceName);
        Assert.assertTrue(isDeleted, "Failed to delete the GeoFence! It is still present in the listing.");
        System.out.println("Successfully deleted and verified deletion of GeoFence: " + geoFenceName);
    }
}
