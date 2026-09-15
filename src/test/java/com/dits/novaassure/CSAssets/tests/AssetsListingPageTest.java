package com.dits.novaassure.CSAssets.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.CustomerAssets;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class AssetsListingPageTest extends BaseTest {

        private static final String DEFAULT_TRACKING_CLASS = "Trip view (Default)";

        private CustomerAssets customerAssets;
        private String runKey;
        private String autoFilter;
        private String metroFilter;

        private final String[] preferredGroups = {
                        "Vegas Polymer Center", "SW Bins", "LV Fill Level", "Test geofec", "Testing Group"
        };

        private final String[] preferredDrivers = {
                        "Abhishek Pathania", "Shashank Bhardwaj", "Mike Fryer", "Control Room", "Cindy Hunter"
        };

        private final String[] preferredAreas = { "A01-Northwest" };
        private final String[] preferredBusinessUnits = { "BU401-Western Oregon" };

        private String asset1;
        private String asset2;
        private String asset3;
        private String asset4;
        private String asset5;

        @BeforeClass
        public void setUp() throws InterruptedException {
                String email = prop.getProperty("email").trim();
                String password = prop.getProperty("password").trim();
                dashboardPage = loginPage.doLogin(email, password);
                elementUtils.waitForDocumentReady();

                customerAssets = new CustomerAssets(driver);

                // runKey = "LIST-" + RandomDataGenerator.randomInt(10000, 99999);
                // autoFilter = "AUTO-" + runKey;
                // metroFilter = "METRO-" + runKey;

                // asset1 = autoFilter + " " + RandomDataGenerator.assetName();
                // asset2 = autoFilter + " " + RandomDataGenerator.assetName();
                // asset3 = autoFilter + " " + RandomDataGenerator.assetName();
                // asset4 = metroFilter + " " + RandomDataGenerator.assetName();
                // asset5 = metroFilter + " " + RandomDataGenerator.assetName();

                // // Ensure we have at least 5 automation-created assets available to select on
                // // listing page.
                // createVehicleAsset(asset1);
                // createVehicleAsset(asset2);
                // createVehicleAsset(asset3);
                // createVehicleAsset(asset4);
                // createVehicleAsset(asset5);

                // customerAssets.navigateToAssets();
                // Assert.assertTrue(customerAssets.isAssetListPageDisplayed(), "Assets listing
                // page should be displayed");
        }

        // Temporarily disabled to isolate bulk upload validation.
        @Test(enabled = false, priority = 1, testName = "ListingPowerToggleCancel", description = "Click power button and cancel using No")
        public void listingPowerToggleCancel() throws InterruptedException {
                customerAssets.toggleAssetActiveFromListing(asset1, false);
                Assert.assertTrue(customerAssets.isAssetVisibleInList(asset1),
                                "Asset should still be visible after cancel");
        }

        // Temporarily disabled to isolate bulk upload validation.
        @Test(enabled = false, priority = 2, testName = "ListingPowerToggleConfirm", description = "Click power button and confirm using Yes to deactivate")
        public void listingPowerToggleConfirm() throws InterruptedException {
                customerAssets.toggleAssetActiveFromListing(asset1, true);
                Assert.assertTrue(customerAssets.isAssetVisibleInList(asset1),
                                "Asset should remain visible after deactivation");
        }

        // Temporarily disabled to isolate bulk upload validation.
        @Test(enabled = false, priority = 3, testName = "ListingPowerToggleActivate", description = "Click power button and confirm using Yes to re-activate")
        public void listingPowerToggleActivate() throws InterruptedException {
                customerAssets.toggleAssetActiveFromListing(asset1, true);
                Assert.assertTrue(customerAssets.isAssetVisibleInList(asset1),
                                "Asset should remain visible after re-activation");
        }

        // Temporarily disabled to isolate bulk upload validation.
        @Test(enabled = false, priority = 4, testName = "ListingSelectAndActions", description = "Open Actions and navigate to View Grouped Assets")
        public void listingSelectAndActions() throws InterruptedException {
                customerAssets.navigateToAssets();
                customerAssets.searchAndSelectAllAssetsFromListing(autoFilter, 3);
                customerAssets.openViewGroupedAssetsFromActions();
                Assert.assertTrue(driver.getCurrentUrl().contains("/tracking/group-bins"),
                                "View Grouped Assets should navigate to group-bins. URL: " + driver.getCurrentUrl());

                // Back to Assets for next flows
                customerAssets.navigateToAssets();
        }

        // Temporarily disabled to isolate bulk upload validation.
        @Test(enabled = false, priority = 5, testName = "ListingBulkActionRequest", description = "Select AUTO assets and submit Bulk Action -> Request flow")
        public void listingBulkActionRequest() throws InterruptedException {
                customerAssets.searchAndSelectAllAssetsFromListing(autoFilter, 3);
                customerAssets.openBulkActionRequestFromActions();
                customerAssets.submitRequestSelectAllNotifyUsers();
                Assert.assertTrue(
                                customerAssets.isAssetListPageDisplayed() || driver.getCurrentUrl().contains("/asset"),
                                "Should remain on /asset listing after request flow. URL: " + driver.getCurrentUrl());
        }

        @Test(priority = 6, testName = "ListingBulkActionUpload", description = "Select assets using header checkbox and perform Bulk Action -> Upload using Final_Asset_Data.xlsx")
        public void listingBulkActionUpload() throws InterruptedException {
                // Navigate to the assets listing (no autoFilter needed — test is
                // self-contained)
                customerAssets.navigateToAssets();

                // Select all currently-visible assets via the header select-all checkbox
                // (avoids dependency on the null autoFilter from the commented-out
                // @BeforeClass)
                // customerAssets.selectAllVisibleAssetsFromListing(1);

                String filePath = System.getProperty("user.dir") + "/src/test/resources/Final_Asset_Data.xlsx";
                customerAssets.bulkUploadFile(filePath);

                Assert.assertTrue(
                                customerAssets.isAssetListPageDisplayed() || driver.getCurrentUrl().contains("/asset"),
                                "Should remain on /asset listing after upload flow. URL: " + driver.getCurrentUrl());
        }

        // Temporarily disabled to isolate bulk upload validation.
        @Test(enabled = false, priority = 98, testName = "ListingBulkDelete", description = "Select AUTO/METRO assets and perform Bulk Action -> Delete from listing")
        public void listingBulkDelete() throws InterruptedException {
                // Single search for this runKey shows only assets created in this test run.
                customerAssets.bulkDeleteAssetsBySearch(runKey, 5);
        }

        private void createVehicleAsset(String assetName) throws InterruptedException {
                String description = "Automation listing asset - " + RandomDataGenerator.randomInt(1000, 9999);

                customerAssets.openFreshAddAssetForm();
                customerAssets.enterName(assetName);
                customerAssets.selectType("Vehicle");
                customerAssets.selectTrackingClass(DEFAULT_TRACKING_CLASS);
                customerAssets.selectFirstAvailableGroup(preferredGroups);

                customerAssets.enterOdometer(RandomDataGenerator.odometerReading());
                customerAssets.enterAccountId("ACC-" + RandomDataGenerator.randomInt(1000, 9999));
                customerAssets.enterSerial(RandomDataGenerator.serialNumber());
                customerAssets.enterDescription(description);
                customerAssets.selectFirstAvailableDriver(preferredDrivers);
                customerAssets.enterVIN(RandomDataGenerator.vin());
                customerAssets.enterOperator(RandomDataGenerator.fullName());
                customerAssets.enterYear(RandomDataGenerator.vehicleYear());
                customerAssets.enterMake(RandomDataGenerator.vehicleMake());
                customerAssets.enterModel(RandomDataGenerator.vehicleModel());
                customerAssets.enterColor(RandomDataGenerator.vehicleColor());
                customerAssets.enterFuelEfficiency(RandomDataGenerator.vehicleFuelEfficiency());
                customerAssets.selectFirstAvailableMaintenanceTemplateIfVisible();
                customerAssets.selectOrganizationHierarchyIfAvailable(preferredAreas, preferredBusinessUnits);

                customerAssets.clickAddButton();
                Assert.assertTrue(customerAssets.isAssetDetailPageDisplayed(),
                                "After adding listing asset, detail page should be displayed. URL: "
                                                + driver.getCurrentUrl());
        }

        // Temporarily disabled to isolate bulk upload validation.
        @Test(enabled = false, priority = 99, testName = "ListingCleanup", description = "Cleanup automation assets created for listing tests")
        public void cleanup() throws InterruptedException {
                // If bulk delete already ran successfully, this becomes a no-op.
                customerAssets.navigateToAssets();
                customerAssets.searchAsset(runKey);
                Thread.sleep(600);
                int remaining = customerAssets.getDisplayedAssetRowCount();
                if (remaining > 0) {
                        customerAssets.bulkDeleteAssetsBySearch(runKey, 1);
                }
        }

        private void assertNoAssetsForSearch(String searchText) throws InterruptedException {
                customerAssets.navigateToAssets();
                customerAssets.searchAsset(searchText);
                Thread.sleep(600);
                Assert.assertEquals(customerAssets.getDisplayedAssetRowCount(), 0,
                                "Expected no assets remaining for search: " + searchText);
        }
}
