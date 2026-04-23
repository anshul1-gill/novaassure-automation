package com.dits.novaassure.customer.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.CustomerDetailPage;
import com.dits.novaassure.pages.CustomerRevamp;
import com.dits.novaassure.utilities.RandomDataGenerator;

public class AddCustomers extends BaseTest {

        private CustomerRevamp customerRevamp;
        private CustomerDetailPage customerDetailPage;

        // Test Data
        private String customerName;
        private String lat = "28";
        private String lon = "132";
        private String zoom = "12";
        private String graceSpeed = "5";
        private String mapRefresh = "60";
        private final String customerType = "Default";
        private final String customerProfile = "Fleet Advanced";
        private final String customerStatus = "Active";
        private final String customerTrial = "False";
        private final String customerLocale = "English";
        private final String customerMetric = "Imperial";
        private final String customerTimeFormat = "AM/PM";
        private final String customerMapType = "Roadmap";
        private final String customerAssetType = "Mobile";
        private final String customerRetention = "180 Days";
        private final String customerSettingOne = "LoadOpenStreetMapDetails";
        private final String customerSettingTwo = "ShowVIN";

        @BeforeClass
        public void setUp() throws InterruptedException {
                // Step 1: Login with valid credentials
                String email = prop.getProperty("email").trim();
                String password = prop.getProperty("password").trim();
                dashboardPage = loginPage.doLogin(email, password);
                Thread.sleep(3000);
                System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

                // Step 2: Switch to Admin side
                dashboardPage.switchToAdmin();
                Thread.sleep(2000);

                // Step 3: Initialize Page Object
                customerRevamp = new CustomerRevamp(driver);

                // Generate dynamic data
                customerName = RandomDataGenerator.customerName();

                System.out.println("======= TEST DATA =======");
                System.out.println("Customer Name : " + customerName);
                System.out.println("==========================");
        }

        @Test(priority = 1, description = "Navigate to Customers Revamping page")
        public void verifyNavigateToCustomersRevamp() throws InterruptedException {
                customerRevamp.navigateToCustomersRevamp();
                Assert.assertTrue(driver.getCurrentUrl().contains("customer"),
                                "Should navigate to customer revamp page. URL: " + driver.getCurrentUrl());
        }

        @Test(priority = 2, description = "Click Add Customer and fill the form")
        public void verifyAddCustomer() throws InterruptedException {
                String logoPath = System.getProperty("user.dir") + "/src/test/resources/sample-images/images.jpeg";

                customerRevamp.clickAddCustomer();

                customerRevamp.enterName(customerName);
                customerRevamp.selectType(customerType);
                customerRevamp.selectProfile(customerProfile); // profile selection depends on existing data
                customerRevamp.selectStatus(customerStatus);
                customerRevamp.selectTrial(customerTrial);

                customerRevamp.uploadHeaderImage(logoPath);

                customerRevamp.enterLatitude(lat);
                customerRevamp.enterLongitude(lon);
                customerRevamp.enterZoom(zoom);

                customerRevamp.selectLocaleBySearch(customerLocale);
                customerRevamp.selectMetric(customerMetric);
                customerRevamp.selectTimezoneBySearch();
                customerRevamp.selectTimeFormat(customerTimeFormat);
                customerRevamp.selectMapType(customerMapType);
                customerRevamp.selectDefaultAssetType(customerAssetType);

                customerRevamp.selectRetention(customerRetention);
                customerRevamp.enterGraceSpeed(graceSpeed);
                customerRevamp.enterMapRefresh(mapRefresh);

                customerRevamp.selectCustomerSettingsBySearch(
                                customerSettingOne,
                                customerSettingOne,
                                customerSettingTwo);

                customerRevamp.clickAddButton();
                Thread.sleep(2000);
        }

        @Test(priority = 3, dependsOnMethods = "verifyAddCustomer", description = "Verify created customer data on detail page")
        public void verifyCustomerDetailPageData() throws InterruptedException {
                customerRevamp.openCustomerByName(customerName);

                customerDetailPage = new CustomerDetailPage(driver);
                customerDetailPage.waitForLoaded(customerName);

                Assert.assertTrue(customerDetailPage.containsText(customerName),
                                "Customer name should be visible on detail page");
                Assert.assertTrue(customerDetailPage.containsText(customerType),
                                "Customer type should be visible on detail page");
                Assert.assertTrue(customerDetailPage.containsText(customerProfile),
                                "Customer profile should be visible on detail page");
                Assert.assertTrue(customerDetailPage.containsAnyText(customerStatus, customerStatus.toUpperCase()),
                                "Customer status should be visible on detail page");
                Assert.assertTrue(customerDetailPage.containsText(customerLocale),
                                "Customer locale should be visible on detail page");
                Assert.assertTrue(
                                customerDetailPage.containsAnyText("America/Los_Angeles", "Los_Angeles", "Los Angeles"),
                                "Customer timezone should be visible on detail page");
                // Assert.assertTrue(customerDetailPage.containsText(customerAssetType),
                // "Default asset type should be visible on detail page");
                // Assert.assertTrue(customerDetailPage.containsText(customerSettingOne),
                // "First customer setting should be visible on detail page");
                // Assert.assertTrue(customerDetailPage.containsText(customerSettingTwo),
                // "Second customer setting should be visible on detail page");
        }
}
