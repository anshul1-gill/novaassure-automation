package com.dits.novaassure.CSAssets.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.CustomerAssets;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class CrudVehicle extends BaseTest {

        private static final String DEFAULT_TRACKING_CLASS = "Trip view (Default)";

        private CustomerAssets customerAssets;

        private String vehicleTrackingClass;
        private String description;

        private final String[] preferredGroups = {
                        "Vegas Polymer Center", "SW Bins", "LV Fill Level", "Test geofec", "Testing Group"
        };

        private final String[] preferredDrivers = {
                        "Abhishek Pathania", "Shashank Bhardwaj", "Mike Fryer", "Control Room", "Cindy Hunter"
        };

        private final String[] preferredAreas = {
                        "A01-Northwest"
        };

        private final String[] preferredBusinessUnits = {
                        "BU401-Western Oregon"
        };

        private String vehicleAssetName;
        private String vehicleVIN;
        private String vehicleSerial;
        private String vehicleAccountId;
        private String vehicleOperator;
        private String vehicleMake;
        private String vehicleModel;
        private String vehicleColor;
        private String vehicleYear;
        private String vehicleOdometer;
        private String vehicleFuelEfficiency;
        private String selectedVehicleGroup;

        // ===== Custom Fields =====
        private String powerUnitMake;
        private String powerUnitSerial;
        private String customCustomerName;
        private String compactorMfgr;
        private String customBusinessUnit;
        private String divisionOrganization;
        private String routeNumber;
        private String size;
        private String area;

        @BeforeClass
        public void setUp() throws InterruptedException {
                String email = prop.getProperty("email").trim();
                String password = prop.getProperty("password").trim();
                dashboardPage = loginPage.doLogin(email, password);
                elementUtils.waitForDocumentReady();
                System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

                customerAssets = new CustomerAssets(driver);

                description = "Automated test asset - NovaAssure automation framework";

                vehicleAssetName = RandomDataGenerator.assetName();
                vehicleVIN = RandomDataGenerator.vin();
                vehicleSerial = RandomDataGenerator.serialNumber();
                vehicleAccountId = "ACC-" + RandomDataGenerator.randomInt(1000, 9999);
                vehicleOperator = RandomDataGenerator.fullName();
                vehicleMake = RandomDataGenerator.vehicleMake();
                vehicleModel = RandomDataGenerator.vehicleModel();
                vehicleColor = RandomDataGenerator.vehicleColor();
                vehicleYear = RandomDataGenerator.vehicleYear();
                vehicleOdometer = RandomDataGenerator.odometerReading();
                vehicleFuelEfficiency = RandomDataGenerator.vehicleFuelEfficiency();

                powerUnitMake = RandomDataGenerator.powerUnitMake();
                powerUnitSerial = RandomDataGenerator.powerUnitSerial();
                customCustomerName = RandomDataGenerator.customerName();
                compactorMfgr = RandomDataGenerator.compactorManufacturer();
                customBusinessUnit = RandomDataGenerator.customBusinessUnit();
                divisionOrganization = RandomDataGenerator.divisionOrganization();
                routeNumber = RandomDataGenerator.routeNumber();
                size = RandomDataGenerator.size();
                area = RandomDataGenerator.area();

                System.out.println("=========== ASSET TEST DATA ===========");
                System.out.println("--- Vehicle ---");
                System.out.println("  Name     : " + vehicleAssetName);
                System.out.println("  VIN      : " + vehicleVIN);
                System.out.println("  Year     : " + vehicleYear);
                System.out.println("========================================");
        }

        @Test(priority = 1, testName = "CrudVehicleAdd", description = "Add Vehicle asset end-to-end")
        public void addAssetsVehicle() throws InterruptedException {
                System.out.println("===== Adding VEHICLE type asset =====");
                openAndVerifyFreshAddAssetForm("Vehicle");

                customerAssets.enterName(vehicleAssetName);
                customerAssets.selectType("Vehicle");
                vehicleTrackingClass = selectAndVerifyDefaultTrackingClass();

                System.out.println("Step: Selecting Group...");
                selectedVehicleGroup = customerAssets.selectFirstAvailableGroup(preferredGroups);
                System.out.println("Step complete: Group selected -> " + selectedVehicleGroup);

                customerAssets.enterOdometer(vehicleOdometer);
                customerAssets.enterAccountId(vehicleAccountId);
                customerAssets.enterSerial(vehicleSerial);
                customerAssets.enterDescription(description);
                customerAssets.selectFirstAvailableDriver(preferredDrivers);
                customerAssets.enterVIN(vehicleVIN);
                customerAssets.enterOperator(vehicleOperator);
                customerAssets.enterYear(vehicleYear);
                customerAssets.enterMake(vehicleMake);
                customerAssets.enterModel(vehicleModel);
                customerAssets.enterColor(vehicleColor);
                customerAssets.enterFuelEfficiency(vehicleFuelEfficiency);
                customerAssets.selectFirstAvailableMaintenanceTemplateIfVisible();
                customerAssets.fillCustomFieldsIfAvailable(powerUnitMake, powerUnitSerial, customCustomerName,
                                compactorMfgr, customBusinessUnit, divisionOrganization, routeNumber, size, area);
                customerAssets.selectOrganizationHierarchyIfAvailable(preferredAreas, preferredBusinessUnits);

                customerAssets.clickAddButton();
                Assert.assertTrue(customerAssets.isAssetDetailPageDisplayed(),
                                "After adding Vehicle, asset detail page should be displayed. URL: "
                                                + driver.getCurrentUrl());

                System.out.println("Tracking class selected: " + vehicleTrackingClass);
                System.out.println("Vehicle group selected: " + selectedVehicleGroup);
                System.out.println("Vehicle asset submitted. URL: " + driver.getCurrentUrl());
        }

        @Test(priority = 2, dependsOnMethods = "addAssetsVehicle", testName = "EditAssetsValidation - Vehicle",
                        description = "Edit form validations for Vehicle asset")
        public void editAssetsValidation() throws InterruptedException {
                System.out.println("===== Validating VEHICLE asset fields (Edit) =====");

                SoftAssert softAssert = new SoftAssert();
                customerAssets.expandAllDetailSections();
                customerAssets.clickEditButton();
                Assert.assertTrue(customerAssets.isAddAssetFormDisplayed(),
                                "Edit form should be displayed for Vehicle validation. URL: " + driver.getCurrentUrl());
                try {
                        // Fill maximum fields with valid data first.
                        customerAssets.enterOdometer(vehicleOdometer);
                        customerAssets.enterAccountId(vehicleAccountId);
                        customerAssets.enterSerial(vehicleSerial);
                        customerAssets.enterDescription(description + " - edit validation " + RandomDataGenerator.randomInt(10, 99));
                        customerAssets.selectFirstAvailableDriver(preferredDrivers);
                        customerAssets.enterVIN(vehicleVIN);
                        customerAssets.enterOperator(vehicleOperator);
                        customerAssets.enterYear(vehicleYear);
                        customerAssets.enterMake(vehicleMake);
                        customerAssets.enterModel(vehicleModel);
                        customerAssets.enterColor(vehicleColor);
                        customerAssets.enterFuelEfficiency(vehicleFuelEfficiency);
                        customerAssets.selectFirstAvailableMaintenanceTemplateIfVisible();
                        customerAssets.fillCustomFieldsIfAvailable(powerUnitMake, powerUnitSerial, customCustomerName,
                                        compactorMfgr, customBusinessUnit, divisionOrganization, routeNumber, size, area);
                        customerAssets.selectOrganizationHierarchyIfAvailable(preferredAreas, preferredBusinessUnits);

                        // Character-limit validation (only if the input exposes maxlength).
                        Integer maxLen = customerAssets.getNameMaxLength();
                        if (maxLen != null && maxLen > 0) {
                                String tooLongName = "A".repeat(maxLen + 10);
                                customerAssets.forceSetName(tooLongName);
                                String actual = customerAssets.getNameValue();
                                softAssert.assertTrue(actual.length() <= maxLen,
                                                "Name should not allow more than maxlength=" + maxLen + " characters.");
                                customerAssets.forceSetName(vehicleAssetName);
                        }

                        // Negative validation in ONE edit session.
                        customerAssets.forceSetName(""); // mandatory
                        customerAssets.forceSetVIN("123"); // invalid format/length
                        customerAssets.forceSetYear("abcd"); // special chars in numeric field
                        customerAssets.enterFuelEfficiency("abc"); // special chars in numeric field
                        customerAssets.enterOdometer("-1"); // negative numeric

                        customerAssets.clickUpdateExpectValidationError();
                        softAssert.assertTrue(customerAssets.isAddAssetFormDisplayed(),
                                        "After validation-blocked Update, edit form should remain open.");
                        softAssert.assertTrue(customerAssets.hasAnyValidationError()
                                        || customerAssets.isToastMessageDisplayed()
                                        || customerAssets.isUpdateButtonDisabled(),
                                        "Expected validation errors to block Vehicle Update.");

                        // Restore valid values and Update once.
                        customerAssets.forceSetName(vehicleAssetName);
                        customerAssets.forceSetVIN(vehicleVIN);
                        customerAssets.forceSetYear(vehicleYear);
                        customerAssets.enterFuelEfficiency(vehicleFuelEfficiency);
                        customerAssets.enterOdometer(vehicleOdometer);
                        customerAssets.enterDescription(description + " - validation pass " + RandomDataGenerator.randomInt(10, 99));

                        customerAssets.clickUpdateButton();
                        customerAssets.waitForAssetDetailPageReady();
                        softAssert.assertTrue(customerAssets.isAssetDetailPageDisplayed(),
                                        "After Vehicle validation update, asset detail page should be displayed. URL: "
                                                        + driver.getCurrentUrl());
                } finally {
                        if (customerAssets.isAddAssetFormDisplayed()) {
                                try {
                                        customerAssets.forceSetName(vehicleAssetName);
                                        customerAssets.forceSetVIN(vehicleVIN);
                                        customerAssets.forceSetYear(vehicleYear);
                                        customerAssets.enterFuelEfficiency(vehicleFuelEfficiency);
                                        customerAssets.enterOdometer(vehicleOdometer);
                                        customerAssets.enterDescription(description + " - cleanup " + RandomDataGenerator.randomInt(10, 99));
                                        customerAssets.clickUpdateButton();
                                        customerAssets.waitForAssetDetailPageReady();
                                } catch (Exception ignored) {
                                }
                        }
                }

                softAssert.assertAll();
        }

        @Test(priority = 3, dependsOnMethods = "editAssetsValidation", testName = "CrudVehicleEdit",
                        description = "Edit Vehicle asset")
        public void editAssetsVehicle() throws InterruptedException {
                String updatedDescription = description + " - updated " + RandomDataGenerator.randomInt(100, 999);

                customerAssets.expandAllDetailSections();
                customerAssets.clickEditButton();
                Assert.assertTrue(customerAssets.isAddAssetFormDisplayed(),
                                "Edit form should be displayed after clicking Edit. URL: " + driver.getCurrentUrl());
                customerAssets.enterDescription(updatedDescription);
                customerAssets.clickUpdateButton();

                customerAssets.waitForAssetDetailPageReady();
                Assert.assertTrue(customerAssets.isAssetDetailPageDisplayed(),
                                "After updating Vehicle, asset detail page should be displayed. URL: "
                                                + driver.getCurrentUrl());
        }

        @Test(priority = 4, dependsOnMethods = "editAssetsVehicle", testName = "CrudVehicleDelete",
                        description = "Delete Vehicle asset")
        public void deleteAssetsVehicle() throws InterruptedException {
                customerAssets.waitForAssetDetailPageReady();
                customerAssets.clickDeleteButtonAndConfirmIfPresent();
                customerAssets.navigateToAssets();
                customerAssets.searchAsset(vehicleAssetName);
                Assert.assertFalse(customerAssets.isAssetVisibleInList(vehicleAssetName),
                                "Deleted vehicle should not be visible in Assets list");
        }

        private String selectAndVerifyDefaultTrackingClass() throws InterruptedException {
                customerAssets.selectTrackingClass(DEFAULT_TRACKING_CLASS);

                String selectedTrackingClass = customerAssets.getSelectedTrackingClass();
                Assert.assertEquals(selectedTrackingClass, DEFAULT_TRACKING_CLASS,
                                "Tracking Class should remain set to the default value");

                System.out.println("Tracking class selected: " + selectedTrackingClass);
                return selectedTrackingClass;
        }

        private void openAndVerifyFreshAddAssetForm(String assetType) throws InterruptedException {
                customerAssets.openFreshAddAssetForm();
                Assert.assertTrue(customerAssets.isAddAssetFormDisplayed(),
                                "Add Asset form should be displayed for " + assetType + ". URL: "
                                                + driver.getCurrentUrl());
        }

        private void assertAssetFlowCompleted(String assetType) throws InterruptedException {
                customerAssets.navigateToAssets();
                Assert.assertTrue(customerAssets.isAssetListPageDisplayed(),
                                assetType + " flow should return to Assets listing page successfully");
        }
}
