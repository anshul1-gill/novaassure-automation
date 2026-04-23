package com.dits.novaassure.CSAssets.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.CustomerAssets;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class AddAssets extends BaseTest {

        private static final String DEFAULT_TRACKING_CLASS = "Trip view (Default)";

        private CustomerAssets customerAssets;

        // ===== Shared Test Data =====
        private String vehicleTrackingClass;
        private String fixedTrackingClass;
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

        // ===== Vehicle Type Test Data =====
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

        // ===== Fixed Type Test Data =====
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

        // ===== Mobile Type Test Data =====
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

        @BeforeClass
        public void setUp() throws InterruptedException {
                String email = prop.getProperty("email").trim();
                String password = prop.getProperty("password").trim();
                dashboardPage = loginPage.doLogin(email, password);
                elementUtils.waitForDocumentReady();
                System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

                customerAssets = new CustomerAssets(driver);

                description = "Automated test asset - NovaAssure automation framework";

                // Vehicle data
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

                // Fixed data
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

                // Mobile data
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

                System.out.println("=========== ASSET TEST DATA ===========");
                System.out.println("--- Vehicle ---");
                System.out.println("  Name     : " + vehicleAssetName);
                System.out.println("  VIN      : " + vehicleVIN);
                System.out.println("  Year     : " + vehicleYear);
                System.out.println("--- Fixed ---");
                System.out.println("  Name     : " + fixedAssetName);
                System.out.println("  Min/Max  : " + fixedMin + " / " + fixedMax);
                System.out.println("  Address  : " + fixedAddress1);
                System.out.println("--- Mobile ---");
                System.out.println("  Name     : " + mobileAssetName);
                System.out.println("  Odometer : " + mobileOdometer);
                System.out.println("  Account  : " + mobileAccountId);
                System.out.println("  Min/Max  : " + mobileMin + " / " + mobileMax);
                System.out.println("  Address  : " + mobileAddress1);
                System.out.println("========================================");
        }

        @Test(priority = 1, description = "Add Vehicle asset end-to-end")
        public void verifyAddVehicleAsset() throws InterruptedException {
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
                customerAssets.selectOrganizationHierarchyIfAvailable(preferredAreas, preferredBusinessUnits);

                customerAssets.clickAddButton();
                assertAssetFlowCompleted("Vehicle");

                System.out.println("Vehicle group selected: " + selectedVehicleGroup);
                System.out.println("Vehicle asset submitted. URL: " + driver.getCurrentUrl());
        }

        @Test(priority = 2, description = "Add Fixed asset end-to-end")
        public void verifyAddFixedAsset() throws InterruptedException {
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
                customerAssets.selectOrganizationHierarchyForFixedAndMobileIfAvailable(preferredAreas,
                                preferredBusinessUnits);

                customerAssets.clickAddButton();
                assertAssetFlowCompleted("Fixed");

                System.out.println("Fixed group selected: " + selectedFixedGroup);
                System.out.println("Fixed device selected: " + selectedFixedDevice);
                System.out.println("Fixed asset submitted. URL: " + driver.getCurrentUrl());
        }

        @Test(priority = 3, description = "Add Mobile asset end-to-end")
        public void verifyAddMobileAsset() throws InterruptedException {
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
                customerAssets.selectOrganizationHierarchyForFixedAndMobileIfAvailable(preferredAreas,
                                preferredBusinessUnits);

                customerAssets.clickAddButton();
                assertAssetFlowCompleted("Mobile");

                System.out.println("Mobile group selected: " + selectedMobileGroup);
                System.out.println("Mobile device selected: " + selectedMobileDevice);
                System.out.println("Mobile asset submitted. URL: " + driver.getCurrentUrl());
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