package com.dits.novaassure.CSAssets.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.CustomerAssets;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class CrudFixed extends BaseTest {

        private static final String DEFAULT_TRACKING_CLASS = "Trip view (Default)";

        private CustomerAssets customerAssets;

        private String fixedTrackingClass;
        private String description;

        private final String[] preferredGroups = {
                        "Vegas Polymer Center", "SW Bins", "LV Fill Level", "Test geofec", "Testing Group"
        };

        private final String[] preferredDrivers = {
                        "Anshul Gill", "Abhishek Pathania", "Shashank Bhardwaj", "Mike Fryer", "Control Room",
                        "Cindy Hunter"
        };

        private final String[] preferredAreas = {
                        "A01-Northwest"
        };

        private final String[] preferredBusinessUnits = {
                        "BU401-Western Oregon"
        };

        private String fixedAssetName;
        private String fixedSerial;
        private String fixedOdometer;
        private String fixedMake;
        private String fixedModel;
        private String fixedAccountId;
        private String fixedMin;
        private String fixedMax;
        private String fixedCountry;
        private String fixedState;
        private String fixedCity;
        private String fixedZipCode;
        private String fixedZone;
        private String fixedLat;
        private String fixedLng;
        private String fixedAddress1;
        private String fixedAddress2;
        private String selectedFixedGroup;
        private String selectedFixedDevice;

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

                fixedAssetName = RandomDataGenerator.assetName();
                fixedSerial = RandomDataGenerator.serialNumber();
                fixedOdometer = RandomDataGenerator.odometerReading();
                fixedMake = RandomDataGenerator.vehicleMake();
                fixedModel = RandomDataGenerator.vehicleModel();
                fixedAccountId = "ACC-" + RandomDataGenerator.randomInt(1000, 9999);
                fixedMin = "0";
                fixedMax = "100";
                fixedCountry = "USA";
                fixedState = "CA";
                fixedCity = "San Francisco";
                fixedZipCode = "94103";
                fixedZone = "Zone-1";
                fixedLat = "37.7749";
                fixedLng = "-122.4194";
                fixedAddress1 = RandomDataGenerator.address();
                fixedAddress2 = "Suite " + RandomDataGenerator.randomInt(100, 999);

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
                System.out.println("--- Fixed ---");
                System.out.println("  Name     : " + fixedAssetName);
                System.out.println("  Min/Max  : " + fixedMin + " / " + fixedMax);
                System.out.println("  Address  : " + fixedAddress1);
                System.out.println("========================================");
        }

        @Test(priority = 1, testName = "CrudFixedAdd", description = "Add Fixed asset end-to-end")
        public void addAssetsFixed() throws InterruptedException {
                System.out.println("===== Adding FIXED type asset =====");
                openAndVerifyFreshAddAssetForm("Fixed");

                customerAssets.enterName(fixedAssetName);
                customerAssets.selectType("Fixed");
                fixedTrackingClass = selectAndVerifyDefaultTrackingClass();

                System.out.println("Step: Selecting Group...");
                selectedFixedGroup = customerAssets.selectFirstAvailableGroup(preferredGroups);
                System.out.println("Step complete: Group selected -> " + selectedFixedGroup);

                customerAssets.enterOdometer(fixedOdometer);
                customerAssets.enterSerial(fixedSerial);
                customerAssets.enterAccountId(fixedAccountId);
                customerAssets.enterDescription(description);
                customerAssets.enterMin(fixedMin);
                customerAssets.enterMax(fixedMax);
                customerAssets.selectFirstAvailableDriver(preferredDrivers);
                customerAssets.enterMake(fixedMake);
                customerAssets.enterModel(fixedModel);

                System.out.println("Step: Selecting Device...");
                selectedFixedDevice = customerAssets.selectFirstAvailableDevice();
                System.out.println("Step complete: Device selected -> " + selectedFixedDevice);

                customerAssets.enterCountry(fixedCountry);
                customerAssets.enterState(fixedState);
                customerAssets.enterCity(fixedCity);
                customerAssets.enterZipCode(fixedZipCode);
                customerAssets.enterZone(fixedZone);
                customerAssets.enterLat(fixedLat);
                customerAssets.enterLng(fixedLng);
                customerAssets.enterAddress1(fixedAddress1);
                customerAssets.enterAddress2(fixedAddress2);
                customerAssets.fillCustomFieldsIfAvailable(powerUnitMake, powerUnitSerial, customCustomerName,
                                compactorMfgr, customBusinessUnit, divisionOrganization, routeNumber, size, area);
                customerAssets.selectOrganizationHierarchyForFixedAndMobileIfAvailable(preferredAreas,
                                preferredBusinessUnits);

                customerAssets.clickAddButton();
                Assert.assertTrue(customerAssets.isAssetDetailPageDisplayed(),
                                "After adding Fixed, asset detail page should be displayed. URL: "
                                                + driver.getCurrentUrl());

                System.out.println("Tracking class selected: " + fixedTrackingClass);
                System.out.println("Fixed group selected: " + selectedFixedGroup);
                System.out.println("Fixed device selected: " + selectedFixedDevice);
                System.out.println("Fixed asset submitted. URL: " + driver.getCurrentUrl());
        }

        @Test(priority = 2, dependsOnMethods = "addAssetsFixed", testName = "EditAssetsValidation - Fixed",
                        description = "Edit form validations for Fixed asset")
        public void editAssetsValidation() throws InterruptedException {
                System.out.println("===== Validating FIXED asset fields (Edit) =====");

                SoftAssert softAssert = new SoftAssert();
                customerAssets.expandAllDetailSections();
                customerAssets.clickEditButton();
                Assert.assertTrue(customerAssets.isAddAssetFormDisplayed(),
                                "Edit form should be displayed for Fixed validation. URL: " + driver.getCurrentUrl());
                try {
                        // Fill maximum fields with valid data first (so we validate more fields on Update).
                        customerAssets.enterOdometer(fixedOdometer);
                        customerAssets.enterSerial(fixedSerial);
                        customerAssets.enterAccountId(fixedAccountId);
                        customerAssets.enterDescription(description + " - edit validation " + RandomDataGenerator.randomInt(10, 99));
                        customerAssets.enterMin(fixedMin);
                        customerAssets.enterMax(fixedMax);
                        customerAssets.selectFirstAvailableDriver(preferredDrivers);
                        customerAssets.enterMake(fixedMake);
                        customerAssets.enterModel(fixedModel);
                        customerAssets.enterCountry(fixedCountry);
                        customerAssets.enterState(fixedState);
                        customerAssets.enterCity(fixedCity);
                        customerAssets.enterZipCode(fixedZipCode);
                        customerAssets.enterZone(fixedZone);
                        customerAssets.enterLat(fixedLat);
                        customerAssets.enterLng(fixedLng);
                        customerAssets.enterAddress1(fixedAddress1);
                        customerAssets.enterAddress2(fixedAddress2);
                        customerAssets.fillCustomFieldsIfAvailable(powerUnitMake, powerUnitSerial, customCustomerName,
                                        compactorMfgr, customBusinessUnit, divisionOrganization, routeNumber, size, area);
                        customerAssets.selectOrganizationHierarchyForFixedAndMobileIfAvailable(preferredAreas,
                                        preferredBusinessUnits);

                        // Character-limit validation (only if the input exposes maxlength).
                        Integer maxLen = customerAssets.getNameMaxLength();
                        if (maxLen != null && maxLen > 0) {
                                String tooLongName = "A".repeat(maxLen + 10);
                                customerAssets.forceSetName(tooLongName);
                                String actual = customerAssets.getNameValue();
                                softAssert.assertTrue(actual.length() <= maxLen,
                                                "Name should not allow more than maxlength=" + maxLen + " characters.");
                                customerAssets.forceSetName(fixedAssetName);
                        }

                        // Negative validation in ONE edit session (no re-edit loops).
                        customerAssets.forceSetName(""); // mandatory
                        customerAssets.enterMin("100"); // Min > Max
                        customerAssets.enterMax("0");
                        customerAssets.forceSetZipCode("abc"); // special chars in numeric field
                        customerAssets.forceSetLat("999"); // out of range
                        customerAssets.forceSetLng("999");
                        customerAssets.enterOdometer("abc"); // special chars in numeric field

                        customerAssets.clickUpdateExpectValidationError();
                        softAssert.assertTrue(customerAssets.isAddAssetFormDisplayed(),
                                        "After validation-blocked Update, edit form should remain open.");
                        softAssert.assertTrue(customerAssets.hasAnyValidationError()
                                        || customerAssets.isToastMessageDisplayed()
                                        || customerAssets.isUpdateButtonDisabled(),
                                        "Expected validation errors to block Fixed Update.");

                        // Restore valid values and Update once.
                        customerAssets.forceSetName(fixedAssetName);
                        customerAssets.enterMin(fixedMin);
                        customerAssets.enterMax(fixedMax);
                        customerAssets.forceSetZipCode(fixedZipCode);
                        customerAssets.forceSetLat(fixedLat);
                        customerAssets.forceSetLng(fixedLng);
                        customerAssets.enterOdometer(fixedOdometer);
                        customerAssets.enterDescription(description + " - validation pass " + RandomDataGenerator.randomInt(10, 99));

                        customerAssets.clickUpdateButton();
                        customerAssets.waitForAssetDetailPageReady();
                        softAssert.assertTrue(customerAssets.isAssetDetailPageDisplayed(),
                                        "After Fixed validation update, asset detail page should be displayed. URL: "
                                                        + driver.getCurrentUrl());
                } finally {
                        // Keep state stable for downstream edit/delete tests even if a validation assertion fails.
                        if (customerAssets.isAddAssetFormDisplayed()) {
                                try {
                                        customerAssets.forceSetName(fixedAssetName);
                                        customerAssets.enterMin(fixedMin);
                                        customerAssets.enterMax(fixedMax);
                                        customerAssets.forceSetZipCode(fixedZipCode);
                                        customerAssets.forceSetLat(fixedLat);
                                        customerAssets.forceSetLng(fixedLng);
                                        customerAssets.enterOdometer(fixedOdometer);
                                        customerAssets.enterDescription(description + " - cleanup " + RandomDataGenerator.randomInt(10, 99));
                                        customerAssets.clickUpdateButton();
                                        customerAssets.waitForAssetDetailPageReady();
                                } catch (Exception ignored) {
                                }
                        }
                }

                softAssert.assertAll();
        }

        @Test(priority = 3, dependsOnMethods = "editAssetsValidation", testName = "CrudFixedEdit",
                        description = "Edit Fixed asset")
        public void editAssetsFixed() throws InterruptedException {
                String updatedDescription = description + " - updated " + RandomDataGenerator.randomInt(100, 999);

                customerAssets.expandAllDetailSections();
                customerAssets.clickEditButton();
                Assert.assertTrue(customerAssets.isAddAssetFormDisplayed(),
                                "Edit form should be displayed after clicking Edit. URL: " + driver.getCurrentUrl());
                customerAssets.enterDescription(updatedDescription);
                customerAssets.clickUpdateButton();

                customerAssets.waitForAssetDetailPageReady();
                Assert.assertTrue(customerAssets.isAssetDetailPageDisplayed(),
                                "After updating Fixed, asset detail page should be displayed. URL: "
                                                + driver.getCurrentUrl());
        }

        @Test(priority = 4, dependsOnMethods = "editAssetsFixed", testName = "CrudFixedDelete",
                        description = "Delete Fixed asset")
        public void deleteAssetsFixed() throws InterruptedException {
                customerAssets.waitForAssetDetailPageReady();
                customerAssets.clickDeleteButtonAndConfirmIfPresent();
                customerAssets.navigateToAssets();
                customerAssets.searchAsset(fixedAssetName);
                Assert.assertFalse(customerAssets.isAssetVisibleInList(fixedAssetName),
                                "Deleted fixed asset should not be visible in Assets list");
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
