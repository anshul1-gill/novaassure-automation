package com.dits.novaassure.customer.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.pages.CustomerRevamp;

public class DeleteCustomers extends BaseTest {

    private CustomerRevamp customerRevamp;
    private String customerName;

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

    @Test(priority = 1, description = "Navigate to Customer Revamp list for delete flow")
    public void verifyNavigateToCustomersRevamp() throws InterruptedException {
        customerRevamp.navigateToCustomersRevamp();
        Assert.assertTrue(driver.getCurrentUrl().contains("customer"),
                "Should navigate to customer revamp page. URL: " + driver.getCurrentUrl());
    }

    @Test(priority = 2, dependsOnMethods = "verifyNavigateToCustomersRevamp",
            description = "Click No in delete confirmation and keep customer")
    public void verifyDeleteCustomerCancelFlow() throws InterruptedException {
        customerName = customerRevamp.getTopCustomerName();
        System.out.println("Customer selected for delete flow: " + customerName);

        customerRevamp.openTopCustomer();
        Assert.assertTrue(customerRevamp.isCustomerDetailPageDisplayed(),
                "Should be on customer detail page before delete cancel flow. URL: " + driver.getCurrentUrl());
        Assert.assertTrue(customerRevamp.isDeleteCustomerButtonDisplayed(),
                "Delete action should be visible on customer detail page");

        String detailUrlBeforeCancel = driver.getCurrentUrl();
        customerRevamp.clickDeleteCustomer();

        Assert.assertTrue(customerRevamp.isConfirmDialogDisplayed(),
                "Delete action should show a confirmation dialog");
        String dialogText = customerRevamp.getConfirmDialogText();
        System.out.println("Delete confirmation message: " + dialogText);
        Assert.assertFalse(dialogText.isBlank(), "Delete confirmation dialog text should not be blank");

        customerRevamp.clickConfirmNo();
        Assert.assertEquals(driver.getCurrentUrl(), detailUrlBeforeCancel,
                "After clicking No, user should remain on the same customer detail page");

        customerRevamp.navigateToCustomersRevamp();
        String topCustomerAfterCancel = customerRevamp.getTopCustomerName();
        System.out.println("Top customer after clicking No: " + topCustomerAfterCancel);
        Assert.assertEquals(topCustomerAfterCancel, customerName,
                "After cancelling delete, the same customer should remain at the top of the list");
    }

    @Test(priority = 3, dependsOnMethods = "verifyDeleteCustomerCancelFlow",
            description = "Click Yes in delete confirmation and remove customer")
    public void verifyDeleteCustomerConfirmFlow() throws InterruptedException {
        customerRevamp.openCustomerByName(customerName);
        Assert.assertTrue(customerRevamp.isCustomerDetailPageDisplayed(),
                "Should be on customer detail page before confirming delete. URL: " + driver.getCurrentUrl());

        customerRevamp.clickDeleteCustomer();
        Assert.assertTrue(customerRevamp.isConfirmDialogDisplayed(),
                "Delete action should show a confirmation dialog");

        String dialogText = customerRevamp.getConfirmDialogText();
        System.out.println("Delete confirmation message before Yes: " + dialogText);
        Assert.assertFalse(dialogText.isBlank(), "Delete confirmation dialog text should not be blank");

        customerRevamp.clickConfirmYes();
        customerRevamp.waitForDeleteCompletion();

        Assert.assertTrue(driver.getCurrentUrl().contains("/admin/customer"),
                "Expected redirect back to customer list after delete. URL: " + driver.getCurrentUrl());

        String topCustomerAfterDelete = customerRevamp.getTopCustomerName();
        System.out.println("Top customer after clicking Yes: " + topCustomerAfterDelete);
        Assert.assertNotEquals(topCustomerAfterDelete, customerName,
                "Deleted top customer should no longer remain at the top of the list");
    }

    @Test(priority = 4, dependsOnMethods = "verifyDeleteCustomerConfirmFlow",
            description = "Verify deleted customer is removed from Customer Revamp list")
    public void verifyDeletedCustomerIsRemovedFromListing() throws InterruptedException {
        customerRevamp.navigateToCustomersRevamp();
        String currentTopCustomer = customerRevamp.getTopCustomerName();
        System.out.println("Current top customer after delete verification: " + currentTopCustomer);
        Assert.assertNotEquals(currentTopCustomer, customerName,
                "Deleted customer should no longer be the top customer in the list");
    }
}
