package com.dits.novaassure.Settings;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.Groups;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class GroupsTest extends BaseTest {

    private Groups groupsPage;
    private String assetGroupName;
    private String geofenceGroupName;

    // Preferred items to search and select
    private final String preferredAssetSearch = "Receiver";
    private final String preferredAssetOption = "Receiver Bin 6302";

    private final String preferredGeofenceSearch = "Las Vegas";
    private final String preferredGeofenceOption = "Las Vegas";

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

        // Step 3: Initialize Groups Page Object
        groupsPage = new Groups(driver);

        // Generate dynamic names
        assetGroupName = "AUTO-ASSET-GP-" + RandomDataGenerator.randomInt(1000, 9999);
        geofenceGroupName = "AUTO-GEOFENCE-GP-" + RandomDataGenerator.randomInt(1000, 9999);

        System.out.println("======= TEST DATA =======");
        System.out.println("Asset Group Name    : " + assetGroupName);
        System.out.println("Geofence Group Name : " + geofenceGroupName);
        System.out.println("==========================");
    }

    @Test(priority = 1, description = "Navigate to Groups module and click Add Group")
    public void testNavigateToGroupsAndOpenAddGroupModal() throws InterruptedException {
        groupsPage.navigateToGroupsModule();
        groupsPage.clickAddGroup();
    }

    @Test(priority = 2, dependsOnMethods = "testNavigateToGroupsAndOpenAddGroupModal", description = "Create, Edit, and Delete an Asset Group")
    public void testCreateAssetGroup() throws InterruptedException {
        groupsPage.enterGroupName(assetGroupName);
        groupsPage.selectDropdownOption("Asset");

        // Search for and select asset.
        // If the preferred option is not found,
        // selectSearchablePrimeNGMultiSelectOption selects the first visible one.
        groupsPage.selectAssetOrGeofence(preferredAssetSearch, preferredAssetOption);

        groupsPage.clickAddButton();
        System.out.println("Successfully submitted Asset Group: " + assetGroupName);

        // Edit Flow
        groupsPage.clickEditGroup();
        String updatedAssetName = assetGroupName + "_UPDATED";
        groupsPage.enterGroupName(updatedAssetName);
        groupsPage.clickUpdateButton();
        System.out.println("Successfully updated Asset Group to: " + updatedAssetName);

        // Delete Flow
        groupsPage.clickDeleteGroupButton();
        groupsPage.clickConfirmYes();
        System.out.println("Successfully deleted Asset Group: " + updatedAssetName);
    }

    @Test(priority = 3, dependsOnMethods = "testCreateAssetGroup", description = "Create, Edit, and Delete a Geofence Group")
    public void testCreateGeofenceGroup() throws InterruptedException {
        groupsPage.clickAddGroup();
        groupsPage.enterGroupName(geofenceGroupName);
        groupsPage.selectDropdownOption("Geofence");

        // Search for and select geofence.
        // If the preferred option is not found,
        // selectSearchablePrimeNGMultiSelectOption selects the first visible one.
        groupsPage.selectAssetOrGeofence(preferredGeofenceSearch, preferredGeofenceOption);

        groupsPage.clickAddButton();
        System.out.println("Successfully submitted Geofence Group: " + geofenceGroupName);

        // Edit Flow
        groupsPage.clickEditGroup();
        String updatedGeofenceName = geofenceGroupName + "_UPDATED";
        groupsPage.enterGroupName(updatedGeofenceName);
        groupsPage.clickUpdateButton();
        System.out.println("Successfully updated Geofence Group to: " + updatedGeofenceName);

        // Delete Flow
        groupsPage.clickDeleteGroupButton();
        groupsPage.clickConfirmYes();
        System.out.println("Successfully deleted Geofence Group: " + updatedGeofenceName);
    }
}
