package com.dits.novaassure.republic;

import com.dits.novaassure.pages.RepublicSupportPage;
import java.net.URI;
import java.util.*;
import org.testng.*;
import org.testng.annotations.*;

public class RepublicSupportTest extends RepublicTestBase {
    private RepublicSupportPage support;
    private final String draft="E2E-Republic-Support-"+UUID.randomUUID().toString().substring(0,8);
    @BeforeClass(dependsOnMethods="browserSetUp") public void authenticate() { login(); support=new RepublicSupportPage(driver); }
    private void form() { open("/support","app-support"); wait.until(d->!support.value("email").isBlank()); }
    private void validDraft() {
        support.set("customerName",draft+"-customer"); support.set("contactName",draft+"-contact"); support.set("email",required("email").trim());
        support.set("phone","5550100100"); support.set("subject",draft+" unsent test draft"); support.set("description","Automation draft for validation, Reset and Cancel. Do not submit."); Assert.assertTrue(support.validDraft());
    }
    private void staysInForm() { Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(),"/support"); Assert.assertTrue(driver.findElements(org.openqa.selenium.By.cssSelector(".p-toast-message-success")).stream().noneMatch(org.openqa.selenium.WebElement::isDisplayed)); }
    @Test(description="Support pre-fills the signed-in email and customer/contact information; the blank subject is invalid")
    public void prefilledContact() { form(); Assert.assertEquals(support.value("email"),required("email").trim()); Assert.assertFalse(support.value("customerName").isBlank()); Assert.assertFalse(support.value("contactName").isBlank()); Assert.assertEquals(support.value("subject"),""); Assert.assertTrue(support.invalid("subject")); }
    @DataProvider public Object[][] requiredFields() { return new Object[][]{{"customerName"},{"email"},{"subject"}}; }
    @Test(dataProvider="requiredFields",description="Each required Support field blocks an otherwise valid draft and renders client validation; no valid submission")
    public void requiredField(String name) { form(); validDraft(); support.set(name,""); Assert.assertTrue(support.invalid(name)); support.submitInvalid(name); Assert.assertFalse(support.error(name).isBlank()); staysInForm(); }
    @DataProvider public Object[][] invalidEmails() { return new Object[][]{{"not-an-email"},{"automation@"},{"@ditstek.com"}}; }
    @Test(dataProvider="invalidEmails",description="Malformed email is invalid in an otherwise valid Support draft and stays in the form")
    public void emailFormat(String address) { form(); validDraft(); support.set("email",address); Assert.assertTrue(support.invalid("email")); support.submitInvalid("email"); Assert.assertFalse(support.error("email").isBlank()); staysInForm(); }
    @Test(description="Whitespace-only Support subject is invalid and cannot be submitted")
    public void whitespaceSubject() { form(); validDraft(); support.set("subject","   "); Assert.assertTrue(support.invalid("subject")); support.submitInvalid("subject"); Assert.assertFalse(support.error("subject").isBlank()); staysInForm(); }
    @Test(description="Reset restores original prefilled identity and clears all ticket draft fields")
    public void resetDraft() { form(); var baseline=support.values(); validDraft(); support.reset(); Assert.assertEquals(support.values(),baseline); Assert.assertTrue(support.invalid("subject")); staysInForm(); }
    @Test(description="Cancel returns to the preceding Assets page; reopening Support discards the complete unsent draft")
    public void cancelDraft() { open("/assets","app-assets"); form(); var baseline=support.values(); validDraft(); support.cancel(); wait.until(d->URI.create(d.getCurrentUrl()).getPath().equals("/assets")); ready(); form(); Assert.assertEquals(support.values(),baseline); }
    @Test(description="A full reload discards the unsent Support draft and restores default contact information")
    public void reloadDraft() { form(); var baseline=support.values(); validDraft(); form(); Assert.assertEquals(support.values(),baseline); }
}
