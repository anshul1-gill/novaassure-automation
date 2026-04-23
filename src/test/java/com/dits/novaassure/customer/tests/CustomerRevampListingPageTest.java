package com.dits.novaassure.customer.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.CustomerRevamp;

public class CustomerRevampListingPageTest extends BaseTest {

        private CustomerRevamp customerRevamp;
        private String firstCustomerName;
        private String secondCustomerName;
        private final String[] assignableProfiles = {
                        "Fleet Advanced",
                        "Asset Management",
                        "Mpers Field Service"
        };

        @BeforeClass
        public void setUp() throws InterruptedException {
                String email = prop.getProperty("email").trim();
                String password = prop.getProperty("password").trim();
                dashboardPage = loginPage.doLogin(email, password);
                Thread.sleep(3000);
                System.out.println("Logged in successfully. URL: " + driver.getCurrentUrl());

                dashboardPage.switchToAdmin();
                Thread.sleep(2000);

                customerRevamp = new CustomerRevamp(driver);
        }

        @Test(priority = 1, description = "Navigate to Customer Revamp listing page")
        public void verifyNavigateToCustomersRevamp() throws InterruptedException {
                customerRevamp.navigateToCustomersRevamp();
                Assert.assertTrue(driver.getCurrentUrl().contains("customer"),
                                "Should navigate to customer revamp page. URL: " + driver.getCurrentUrl());

                firstCustomerName = customerRevamp.getCustomerNameByRowIndex(1);
                secondCustomerName = customerRevamp.getCustomerNameByRowIndex(2);
        }

        @Test(priority = 2, dependsOnMethods = "verifyNavigateToCustomersRevamp", description = "Verify row status modal opens and cancel keeps original status")
        public void verifySingleCustomerStatusModalCancelFlow() throws InterruptedException {
                customerRevamp.openStatusUpdateModalForRow(1);
                Assert.assertTrue(customerRevamp.isStatusUpdateModalDisplayed(),
                                "Update Customer Status modal should open from row status icon");

                String originalStatus = customerRevamp.getStatusUpdateModalSelectedValue();
                System.out.println("Original status for first row: " + originalStatus);

                String alternateStatus = "Active".equalsIgnoreCase(originalStatus) ? "Inactive" : "Active";
                customerRevamp.selectStatusInStatusUpdateModal(alternateStatus);
                customerRevamp.clickStatusUpdateModalCancel();

                customerRevamp.openStatusUpdateModalForRow(1);
                String statusAfterCancel = customerRevamp.getStatusUpdateModalSelectedValue();
                System.out.println("Status after cancel flow: " + statusAfterCancel);
                Assert.assertEquals(statusAfterCancel, originalStatus,
                                "Cancelling the status modal should keep the original customer status");
                customerRevamp.clickStatusUpdateModalCancel();
        }

        @Test(priority = 3, dependsOnMethods = "verifySingleCustomerStatusModalCancelFlow", description = "Verify single customer status can be updated to Inactive Suspended and Active")
        public void verifySingleCustomerStatusUpdates() throws InterruptedException {
                updateAndVerifyRowStatus(1, "Active");
                updateAndVerifyRowStatus(1, "Inactive");
                updateAndVerifyRowStatus(1, "Suspended");
        }

        @Test(priority = 4, dependsOnMethods = "verifyNavigateToCustomersRevamp", description = "Verify actions menu options appear for selected customers")
        public void verifyActionsMenuOptionsForSelectedCustomers() throws InterruptedException {
                selectFirstTwoCustomers();
                Assert.assertTrue(customerRevamp.isActionsButtonDisplayed(),
                                "Actions button should be visible on Customer Revamp listing page");

                customerRevamp.openListingActionsDropdown();
                Assert.assertTrue(customerRevamp.isActionsMenuOptionDisplayed("Assign Customer Profile"),
                                "Assign Customer Profile option should be visible in Actions menu");
                Assert.assertTrue(customerRevamp.isActionsMenuOptionDisplayed("Bulk Actions"),
                                "Bulk Actions option should be visible in Actions menu");
        }

        @Test(priority = 5, dependsOnMethods = "verifyActionsMenuOptionsForSelectedCustomers", description = "Verify bulk update status modal opens and cancel closes it")
        public void verifyBulkUpdateStatusModalCancelFlow() throws InterruptedException {
                selectFirstTwoCustomers();
                customerRevamp.openListingActionsDropdown();
                customerRevamp.openBulkActionsSubmenu();
                Assert.assertTrue(customerRevamp.isActionsMenuOptionDisplayed("Update Status"),
                                "Update Status option should be visible under Bulk Actions");

                customerRevamp.clickBulkUpdateStatusAction();
                Assert.assertTrue(customerRevamp.isStatusUpdateModalDisplayed(),
                                "Bulk Update Status modal should open for selected customers");

                customerRevamp.clickStatusUpdateModalCancel();
                Assert.assertFalse(customerRevamp.isStatusUpdateModalDisplayed(),
                                "Bulk Update Status modal should close after clicking Cancel");
        }

        @Test(priority = 6, dependsOnMethods = "verifyBulkUpdateStatusModalCancelFlow", description = "Verify bulk update status flow works for selected customers")
        public void verifyBulkUpdateStatusFlow() throws InterruptedException {
                bulkUpdateAndVerifyFirstTwoCustomers("Active");
                bulkUpdateAndVerifyFirstTwoCustomers("Inactive");
                bulkUpdateAndVerifyFirstTwoCustomers("Suspended");
        }

        @Test(priority = 7, dependsOnMethods = "verifyActionsMenuOptionsForSelectedCustomers", description = "Verify assign customer profile dialog opens and can be cancelled")
        public void verifyAssignCustomerProfileModalCancelFlow() throws InterruptedException {
                selectFirstTwoCustomers();
                customerRevamp.openListingActionsDropdown();
                customerRevamp.clickAssignCustomerProfileAction();

                Assert.assertTrue(customerRevamp.isAssignCustomerProfileDialogDisplayed(),
                                "Assign Customer Profile dialog should open from Actions menu");

                customerRevamp.clickActiveDialogCancelButton();
                Assert.assertFalse(customerRevamp.isAssignCustomerProfileDialogDisplayed(),
                                "Assign Customer Profile dialog should close after clicking Cancel");
        }

        @Test(priority = 8, dependsOnMethods = "verifyAssignCustomerProfileModalCancelFlow", description = "Verify assign customer profile can be updated for selected customers")
        public void verifyAssignCustomerProfileUpdateFlow() throws InterruptedException {
                for (String profileName : assignableProfiles) {
                        selectFirstTwoCustomers();
                        customerRevamp.openListingActionsDropdown();
                        customerRevamp.clickAssignCustomerProfileAction();

                        Assert.assertTrue(customerRevamp.isAssignCustomerProfileDialogDisplayed(),
                                        "Assign Customer Profile dialog should open before selecting profile");

                        customerRevamp.selectCustomerProfileInAssignDialog(profileName);
                        customerRevamp.clickAssignCustomerProfileAssignButton();

                        customerRevamp.navigateToCustomersRevamp();
                        String firstRowProfile = customerRevamp.getCustomerProfileByRowIndex(1);
                        String secondRowProfile = customerRevamp.getCustomerProfileByRowIndex(2);
                        Assert.assertEquals(firstRowProfile, profileName,
                                        "First selected customer should show updated profile '" + profileName
                                                        + "' in the Customer Profile column");
                        Assert.assertEquals(secondRowProfile, profileName,
                                        "Second selected customer should show updated profile '" + profileName
                                                        + "' in the Customer Profile column");
                }
        }

        @Test(priority = 9, dependsOnMethods = "verifyAssignCustomerProfileUpdateFlow", description = "Verify switch to customer flow works from the listing page")
        public void verifySwitchToCustomerFlow() throws InterruptedException {
                customerRevamp.navigateToCustomersRevamp();
                customerRevamp.clickSwitchToCustomerByRowIndex(1);

                String switchedUrl = driver.getCurrentUrl();
                Assert.assertFalse(switchedUrl.contains("/admin"),
                                "Switch action should move user to customer side. URL: " + switchedUrl);
                Assert.assertTrue(switchedUrl.contains("dashboard")
                                || switchedUrl.contains("customer")
                                || switchedUrl.contains("trackingV1"),
                                "Switch action should land on customer side page. URL: " + switchedUrl);

                dashboardPage.switchToAdmin();
                customerRevamp.navigateToCustomersRevamp();
                Assert.assertTrue(customerRevamp.isCustomerRevampListingLoaded(),
                                "Customer Revamp listing should load after switching back to Admin");
        }

        @Test(priority = 10, dependsOnMethods = "verifySwitchToCustomerFlow", description = "Verify export button is available and clickable on listing page")
        public void verifyExportButtonFlow() throws InterruptedException {
                customerRevamp.navigateToCustomersRevamp();
                Assert.assertTrue(customerRevamp.isExportButtonDisplayed(),
                                "Export button should be visible on Customer Revamp listing page");

                String listingUrl = driver.getCurrentUrl();
                customerRevamp.clickExportButton();

                Assert.assertTrue(driver.getCurrentUrl().contains("/admin/customer"),
                                "Export action should keep user on customer listing page. URL: "
                                                + driver.getCurrentUrl());
                Assert.assertEquals(driver.getCurrentUrl(), listingUrl,
                                "Export click should not navigate away from the customer listing page");
        }

        private void updateAndVerifyRowStatus(int rowIndex, String expectedStatus) throws InterruptedException {
                String customerName = customerRevamp.getCustomerNameByRowIndex(rowIndex);
                customerRevamp.openStatusUpdateModalForRow(rowIndex);
                customerRevamp.selectStatusInStatusUpdateModal(expectedStatus);
                customerRevamp.clickStatusUpdateModalUpdate();
                verifyCustomerStatusValue(customerName, expectedStatus);
        }

        private void bulkUpdateAndVerifyFirstTwoCustomers(String expectedStatus) throws InterruptedException {
                selectFirstTwoCustomers();
                customerRevamp.openListingActionsDropdown();
                customerRevamp.openBulkActionsSubmenu();
                customerRevamp.clickBulkUpdateStatusAction();
                customerRevamp.selectStatusInStatusUpdateModal(expectedStatus);
                customerRevamp.clickStatusUpdateModalUpdate();

                verifyCustomerStatusValue(firstCustomerName, expectedStatus);
                verifyCustomerStatusValue(secondCustomerName, expectedStatus);
        }

        private void verifyRowStatusValue(int rowIndex, String expectedStatus) throws InterruptedException {
                customerRevamp.openStatusUpdateModalForRow(rowIndex);
                String actualStatus = customerRevamp.getStatusUpdateModalSelectedValue();
                System.out.println("Row " + rowIndex + " status during bulk verification: " + actualStatus);
                Assert.assertEquals(actualStatus, expectedStatus,
                                "Row " + rowIndex + " should reflect bulk-updated status '" + expectedStatus + "'");
                customerRevamp.clickStatusUpdateModalCancel();
        }

        private void verifyCustomerStatusValue(String customerName, String expectedStatus) throws InterruptedException {
                String actualStatus = "";

                for (int attempt = 1; attempt <= 4; attempt++) {
                        customerRevamp.navigateToCustomersRevamp();
                        customerRevamp.openStatusUpdateModalForCustomer(customerName);
                        actualStatus = customerRevamp.getStatusUpdateModalSelectedValue();
                        System.out.println("Customer '" + customerName + "' status during bulk verification attempt "
                                        + attempt + ": " + actualStatus);

                        if (expectedStatus.equalsIgnoreCase(actualStatus)) {
                                customerRevamp.clickStatusUpdateModalCancel();
                                return;
                        }

                        customerRevamp.clickStatusUpdateModalCancel();
                        Thread.sleep(1000);
                }

                Assert.assertEquals(actualStatus, expectedStatus,
                                "Customer '" + customerName + "' should reflect bulk-updated status '" + expectedStatus
                                                + "'");
        }

        private void selectFirstTwoCustomers() throws InterruptedException {
                customerRevamp.navigateToCustomersRevamp();
                customerRevamp.clearSelectedCustomerCheckboxes();
                customerRevamp.selectCustomerCheckboxByRowIndex(1);
                customerRevamp.selectCustomerCheckboxByRowIndex(2);
                System.out.println("Selected customers for actions: " + firstCustomerName + ", " + secondCustomerName);
        }
}
