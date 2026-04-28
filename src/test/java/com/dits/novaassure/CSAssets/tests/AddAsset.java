package com.dits.novaassure.CSAssets.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.CustomerAssets;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class AddAsset extends BaseTest {

    private static final String DEFAULT_TRACKING_CLASS = "Trip view (Default)";
    private static final String DEFAULT_DESCRIPTION = "Automated test asset - NovaAssure automation framework";
    private CustomerAssets customerAssets;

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

    // Data for Fixed Asset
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

    // Data for Mobile Asset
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

    // Data for Vehicle Asset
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

    @BeforeClass
    public void setUp() throws InterruptedException {
        String email = prop.getProperty("email").trim();
        String password = prop.getProperty("password").trim();
        dashboardPage = loginPage.doLogin(email, password);
        elementUtils.waitForDocumentReady();
        customerAssets = new CustomerAssets(driver);

        // Initialize Fixed Data
        fixedAssetName = "AUTO-FIXED-" + RandomDataGenerator.randomInt(1000, 9999);
        fixedSerial = RandomDataGenerator.serialNumber();
        fixedOdometer = RandomDataGenerator.odometerReading();
        fixedMake = RandomDataGenerator.vehicleMake();
        fixedModel = RandomDataGenerator.vehicleModel();
        fixedAccountId = "ACC-F-" + RandomDataGenerator.randomInt(1000, 9999);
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

        // Initialize Mobile Data
        mobileAssetName = "AUTO-MOBILE-" + RandomDataGenerator.randomInt(1000, 9999);
        mobileSerial = RandomDataGenerator.serialNumber();
        mobileOdometer = String.valueOf(RandomDataGenerator.randomInt(100, 999));
        mobileAccountId = "ACC-M-" + RandomDataGenerator.randomInt(1000, 9999);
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

        // Initialize Vehicle Data
        vehicleAssetName = "AUTO-VEHICLE-" + RandomDataGenerator.randomInt(1000, 9999);
        vehicleVIN = RandomDataGenerator.vin();
        vehicleSerial = RandomDataGenerator.serialNumber();
        vehicleAccountId = "ACC-V-" + RandomDataGenerator.randomInt(1000, 9999);
        vehicleOperator = RandomDataGenerator.fullName();
        vehicleMake = RandomDataGenerator.vehicleMake();
        vehicleModel = RandomDataGenerator.vehicleModel();
        vehicleColor = RandomDataGenerator.vehicleColor();
        vehicleYear = RandomDataGenerator.vehicleYear();
        vehicleOdometer = RandomDataGenerator.odometerReading();
        vehicleFuelEfficiency = RandomDataGenerator.vehicleFuelEfficiency();
    }

    @Test(priority = 1, description = "Add Fixed Asset")
    public void addFixedAsset() throws InterruptedException {
        customerAssets.navigateToAssets();
        customerAssets.openFreshAddAssetForm();
        customerAssets.enterName(fixedAssetName);
        customerAssets.selectType("Fixed");
        customerAssets.selectTrackingClass(DEFAULT_TRACKING_CLASS);
        customerAssets.selectAllGroups();
        customerAssets.enterOdometer(fixedOdometer);
        customerAssets.enterSerial(fixedSerial);
        customerAssets.enterAccountId(fixedAccountId);
        customerAssets.enterDescription(DEFAULT_DESCRIPTION);
        customerAssets.enterMin(fixedMin);
        customerAssets.enterMax(fixedMax);
        customerAssets.selectFirstAvailableDriver(preferredDrivers);
        customerAssets.enterMake(fixedMake);
        customerAssets.enterModel(fixedModel);
        customerAssets.selectFirstAvailableDevice();
        customerAssets.enterCountry(fixedCountry);
        customerAssets.enterState(fixedState);
        customerAssets.enterCity(fixedCity);
        customerAssets.enterZipCode(fixedZipCode);
        customerAssets.enterZone(fixedZone);
        customerAssets.enterLat(fixedLat);
        customerAssets.enterLng(fixedLng);
        customerAssets.enterAddress1(fixedAddress1);
        customerAssets.enterAddress2(fixedAddress2);
        
        // Custom fields and hierarchy
        customerAssets.fillCustomFieldsIfAvailable(
            RandomDataGenerator.powerUnitMake(), RandomDataGenerator.powerUnitSerial(), 
            RandomDataGenerator.customerName(), RandomDataGenerator.compactorManufacturer(), 
            RandomDataGenerator.customBusinessUnit(), RandomDataGenerator.divisionOrganization(), 
            RandomDataGenerator.routeNumber(), RandomDataGenerator.size(), RandomDataGenerator.area()
        );
        customerAssets.selectOrganizationHierarchyForFixedAndMobileIfAvailable(preferredAreas, preferredBusinessUnits);

        customerAssets.clickAddButton();
        Assert.assertTrue(customerAssets.isAssetDetailPageDisplayed(), "Fixed asset detail page should be displayed after adding.");
    }

    @Test(priority = 2, description = "Add Mobile Asset")
    public void addMobileAsset() throws InterruptedException {
        customerAssets.navigateToAssets();
        customerAssets.openFreshAddAssetForm();
        customerAssets.enterName(mobileAssetName);
        customerAssets.selectType("Mobile");
        customerAssets.selectTrackingClass(DEFAULT_TRACKING_CLASS);
        customerAssets.selectAllGroups();
        customerAssets.enterOdometer(mobileOdometer);
        customerAssets.enterSerial(mobileSerial);
        customerAssets.enterAccountId(mobileAccountId);
        customerAssets.enterDescription(DEFAULT_DESCRIPTION);
        customerAssets.enterMin(mobileMin);
        customerAssets.enterMax(mobileMax);
        customerAssets.selectFirstAvailableDriver(preferredDrivers);
        customerAssets.enterMake(mobileMake);
        customerAssets.enterModel(mobileModel);
        customerAssets.selectFirstAvailableDevice();
        customerAssets.enterCountry(mobileCountry);
        customerAssets.enterState(mobileState);
        customerAssets.enterCity(mobileCity);
        customerAssets.enterZipCode(mobileZipCode);
        customerAssets.enterZone(mobileZone);
        customerAssets.enterLat(mobileLat);
        customerAssets.enterLng(mobileLng);
        customerAssets.enterAddress1(mobileAddress1);
        customerAssets.enterAddress2(mobileAddress2);

        // Custom fields and hierarchy
        customerAssets.fillCustomFieldsIfAvailable(
            RandomDataGenerator.powerUnitMake(), RandomDataGenerator.powerUnitSerial(), 
            RandomDataGenerator.customerName(), RandomDataGenerator.compactorManufacturer(), 
            RandomDataGenerator.customBusinessUnit(), RandomDataGenerator.divisionOrganization(), 
            RandomDataGenerator.routeNumber(), RandomDataGenerator.size(), RandomDataGenerator.area()
        );
        customerAssets.selectOrganizationHierarchyForFixedAndMobileIfAvailable(preferredAreas, preferredBusinessUnits);

        customerAssets.clickAddButton();
        Assert.assertTrue(customerAssets.isAssetDetailPageDisplayed(), "Mobile asset detail page should be displayed after adding.");
    }

    @Test(priority = 3, description = "Add Vehicle Asset")
    public void addVehicleAsset() throws InterruptedException {
        customerAssets.navigateToAssets();
        customerAssets.openFreshAddAssetForm();
        customerAssets.enterName(vehicleAssetName);
        customerAssets.selectType("Vehicle");
        customerAssets.selectTrackingClass(DEFAULT_TRACKING_CLASS);
        customerAssets.selectAllGroups();
        customerAssets.enterOdometer(vehicleOdometer);
        customerAssets.enterAccountId(vehicleAccountId);
        customerAssets.enterSerial(vehicleSerial);
        customerAssets.enterDescription(DEFAULT_DESCRIPTION);
        customerAssets.selectFirstAvailableDriver(preferredDrivers);
        customerAssets.enterVIN(vehicleVIN);
        customerAssets.enterOperator(vehicleOperator);
        customerAssets.enterYear(vehicleYear);
        customerAssets.enterMake(vehicleMake);
        customerAssets.enterModel(vehicleModel);
        customerAssets.enterColor(vehicleColor);
        customerAssets.enterFuelEfficiency(vehicleFuelEfficiency);
        customerAssets.selectFirstAvailableMaintenanceTemplateIfVisible();
        
        // Custom fields and hierarchy
        customerAssets.fillCustomFieldsIfAvailable(
            RandomDataGenerator.powerUnitMake(), RandomDataGenerator.powerUnitSerial(), 
            RandomDataGenerator.customerName(), RandomDataGenerator.compactorManufacturer(), 
            RandomDataGenerator.customBusinessUnit(), RandomDataGenerator.divisionOrganization(), 
            RandomDataGenerator.routeNumber(), RandomDataGenerator.size(), RandomDataGenerator.area()
        );
        customerAssets.selectOrganizationHierarchyIfAvailable(preferredAreas, preferredBusinessUnits);

        customerAssets.clickAddButton();
        Assert.assertTrue(customerAssets.isAssetDetailPageDisplayed(), "Vehicle asset detail page should be displayed after adding.");
    }
}
