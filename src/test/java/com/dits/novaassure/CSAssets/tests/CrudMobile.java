package com.dits.novaassure.CSAssets.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.CustomerAssets;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class CrudMobile extends BaseTest {

        private static final String DEFAULT_TRACKING_CLASS = "Trip view (Default)";

        private CustomerAssets customerAssets;

        private String mobileTrackingClass;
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

        private String mobileAssetName;
        private String mobileSerial;
        private String mobileOdometer;
        private String mobileAccountId;
        private String mobileMake;
        private String mobileModel;
        private String mobileMin;
        private String mobileMax;
        private String mobileCountry;
        private String mobileState;
        private String mobileCity;
        private String mobileZipCode;
        private String mobileZone;
        private String mobileLat;
        private String mobileLng;
        private String mobileAddress1;
        private String mobileAddress2;
        private String selectedMobileGroup;
        private String selectedMobileDevice;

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

                mobileAssetName = RandomDataGenerator.assetName();
                mobileSerial = RandomDataGenerator.serialNumber();
                mobileOdometer = String.valueOf(RandomDataGenerator.randomInt(100, 999));
                mobileAccountId = "ACC-" + RandomDataGenerator.randomInt(1000, 9999);
                mobileMake = RandomDataGenerator.vehicleMake();
                mobileModel = RandomDataGenerator.vehicleModel();
                mobileMin = "0";
                mobileMax = "50";
                mobileCountry = "USA";
                mobileState = "TX";
                mobileCity = "Austin";
                mobileZipCode = "73301";
                mobileZone = "Zone-2";
                mobileLat = "30.2672";
                mobileLng = "-97.7431";
                mobileAddress1 = RandomDataGenerator.address();
                mobileAddress2 = "Unit " + RandomDataGenerator.randomInt(1, 50);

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
                System.out.println("--- Mobile ---");
                System.out.println("  Name     : " + mobileAssetName);
                System.out.println("  Odometer : " + mobileOdometer);
                System.out.println("  Account  : " + mobileAccountId);
                System.out.println("  Min/Max  : " + mobileMin + " / " + mobileMax);
                System.out.println("  Address  : " + mobileAddress1);
                System.out.println("========================================");
        }

        @Test(priority = 1, testName = "CrudMobileAdd", description = "Add Mobile asset end-to-end")
        public void addAssetsMobile() throws InterruptedException {
                System.out.println("===== Adding MOBILE type asset =====");
                openAndVerifyFreshAddAssetForm("Mobile");

                customerAssets.enterName(mobileAssetName);
                customerAssets.selectType("Mobile");
                mobileTrackingClass = selectAndVerifyDefaultTrackingClass();

                System.out.println("Step: Selecting Group...");
                selectedMobileGroup = customerAssets.selectFirstAvailableGroup(preferredGroups);
                System.out.println("Step complete: Group selected -> " + selectedMobileGroup);

                customerAssets.enterOdometer(mobileOdometer);
                customerAssets.enterSerial(mobileSerial);
                customerAssets.enterAccountId(mobileAccountId);
                customerAssets.enterDescription(description);
                customerAssets.enterMin(mobileMin);
                customerAssets.enterMax(mobileMax);
                customerAssets.selectFirstAvailableDriver(preferredDrivers);
                customerAssets.enterMake(mobileMake);
                customerAssets.enterModel(mobileModel);

                System.out.println("Step: Selecting Device...");
                selectedMobileDevice = customerAssets.selectFirstAvailableDevice();
                System.out.println("Step complete: Device selected -> " + selectedMobileDevice);

                customerAssets.enterCountry(mobileCountry);
                customerAssets.enterState(mobileState);
                customerAssets.enterCity(mobileCity);
                customerAssets.enterZipCode(mobileZipCode);
                customerAssets.enterZone(mobileZone);
                customerAssets.enterLat(mobileLat);
                customerAssets.enterLng(mobileLng);
                customerAssets.enterAddress1(mobileAddress1);
                customerAssets.enterAddress2(mobileAddress2);
                customerAssets.fillCustomFieldsIfAvailable(powerUnitMake, powerUnitSerial, customCustomerName,
                                compactorMfgr, customBusinessUnit, divisionOrganization, routeNumber, size, area);
                customerAssets.selectOrganizationHierarchyForFixedAndMobileIfAvailable(preferredAreas,
                                preferredBusinessUnits);

                customerAssets.clickAddButton();
                Assert.assertTrue(customerAssets.isAssetDetailPageDisplayed(),
                                "After adding Mobile, asset detail page should be displayed. URL: "
                                                + driver.getCurrentUrl());

                System.out.println("Tracking class selected: " + mobileTrackingClass);
                System.out.println("Mobile group selected: " + selectedMobileGroup);
                System.out.println("Mobile device selected: " + selectedMobileDevice);
                System.out.println("Mobile asset submitted. URL: " + driver.getCurrentUrl());
        }

        @Test(priority = 2, dependsOnMethods = "addAssetsMobile", testName = "EditAssetsValidation - Mobile",
                        description = "Edit form validations for Mobile asset")
        public void editAssetsValidation() throws InterruptedException {
                System.out.println("===== Validating MOBILE asset fields (Edit) =====");

                SoftAssert softAssert = new SoftAssert();
                customerAssets.expandAllDetailSections();
                customerAssets.clickEditButton();
                Assert.assertTrue(customerAssets.isAddAssetFormDisplayed(),
                                "Edit form should be displayed for Mobile validation. URL: " + driver.getCurrentUrl());
                try {
                        // Fill maximum fields with valid data first.
                        customerAssets.enterOdometer(mobileOdometer);
                        customerAssets.enterSerial(mobileSerial);
                        customerAssets.enterAccountId(mobileAccountId);
                        customerAssets.enterDescription(description + " - edit validation " + RandomDataGenerator.randomInt(10, 99));
                        customerAssets.enterMin(mobileMin);
                        customerAssets.enterMax(mobileMax);
                        customerAssets.selectFirstAvailableDriver(preferredDrivers);
                        customerAssets.enterMake(mobileMake);
                        customerAssets.enterModel(mobileModel);
                        customerAssets.enterCountry(mobileCountry);
                        customerAssets.enterState(mobileState);
                        customerAssets.enterCity(mobileCity);
                        customerAssets.enterZipCode(mobileZipCode);
                        customerAssets.enterZone(mobileZone);
                        customerAssets.enterLat(mobileLat);
                        customerAssets.enterLng(mobileLng);
                        customerAssets.enterAddress1(mobileAddress1);
                        customerAssets.enterAddress2(mobileAddress2);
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
                                customerAssets.forceSetName(mobileAssetName);
                        }

                        // Negative validation in ONE edit session.
                        customerAssets.forceSetName(""); // mandatory
                        customerAssets.enterMin("50"); // Min > Max
                        customerAssets.enterMax("0");
                        customerAssets.forceSetZipCode("abc");
                        customerAssets.forceSetLat("999");
                        customerAssets.forceSetLng("999");
                        customerAssets.enterOdometer("abc");

                        customerAssets.clickUpdateExpectValidationError();
                        softAssert.assertTrue(customerAssets.isAddAssetFormDisplayed(),
                                        "After validation-blocked Update, edit form should remain open.");
                        softAssert.assertTrue(customerAssets.hasAnyValidationError()
                                        || customerAssets.isToastMessageDisplayed()
                                        || customerAssets.isUpdateButtonDisabled(),
                                        "Expected validation errors to block Mobile Update.");

                        // Restore valid values and Update once.
                        customerAssets.forceSetName(mobileAssetName);
                        customerAssets.enterMin(mobileMin);
                        customerAssets.enterMax(mobileMax);
                        customerAssets.forceSetZipCode(mobileZipCode);
                        customerAssets.forceSetLat(mobileLat);
                        customerAssets.forceSetLng(mobileLng);
                        customerAssets.enterOdometer(mobileOdometer);
                        customerAssets.enterDescription(description + " - validation pass " + RandomDataGenerator.randomInt(10, 99));

                        customerAssets.clickUpdateButton();
                        customerAssets.waitForAssetDetailPageReady();
                        softAssert.assertTrue(customerAssets.isAssetDetailPageDisplayed(),
                                        "After Mobile validation update, asset detail page should be displayed. URL: "
                                                        + driver.getCurrentUrl());
                } finally {
                        if (customerAssets.isAddAssetFormDisplayed()) {
                                try {
                                        customerAssets.forceSetName(mobileAssetName);
                                        customerAssets.enterMin(mobileMin);
                                        customerAssets.enterMax(mobileMax);
                                        customerAssets.forceSetZipCode(mobileZipCode);
                                        customerAssets.forceSetLat(mobileLat);
                                        customerAssets.forceSetLng(mobileLng);
                                        customerAssets.enterOdometer(mobileOdometer);
                                        customerAssets.enterDescription(description + " - cleanup " + RandomDataGenerator.randomInt(10, 99));
                                        customerAssets.clickUpdateButton();
                                        customerAssets.waitForAssetDetailPageReady();
                                } catch (Exception ignored) {
                                }
                        }
                }

                softAssert.assertAll();
        }

        @Test(priority = 3, dependsOnMethods = "editAssetsValidation", testName = "CrudMobileEdit",
                        description = "Edit Mobile asset")
        public void editAssetsMobile() throws InterruptedException {
                String updatedDescription = description + " - updated " + RandomDataGenerator.randomInt(100, 999);

                customerAssets.expandAllDetailSections();
                customerAssets.clickEditButton();
                Assert.assertTrue(customerAssets.isAddAssetFormDisplayed(),
                                "Edit form should be displayed after clicking Edit. URL: " + driver.getCurrentUrl());
                customerAssets.enterDescription(updatedDescription);
                customerAssets.clickUpdateButton();

                customerAssets.waitForAssetDetailPageReady();
                Assert.assertTrue(customerAssets.isAssetDetailPageDisplayed(),
                                "After updating Mobile, asset detail page should be displayed. URL: "
                                                + driver.getCurrentUrl());
        }

        @Test(priority = 4, dependsOnMethods = "editAssetsMobile", testName = "CrudMobileDelete",
                        description = "Delete Mobile asset")
        public void deleteAssetsMobile() throws InterruptedException {
                customerAssets.waitForAssetDetailPageReady();
                customerAssets.clickDeleteButtonAndConfirmIfPresent();
                customerAssets.navigateToAssets();
                customerAssets.searchAsset(mobileAssetName);
                Assert.assertFalse(customerAssets.isAssetVisibleInList(mobileAssetName),
                                "Deleted mobile asset should not be visible in Assets list");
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
