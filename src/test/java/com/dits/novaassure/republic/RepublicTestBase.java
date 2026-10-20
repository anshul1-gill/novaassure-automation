package com.dits.novaassure.republic;

import com.dits.novaassure.base.BaseTest;
import com.dits.novaassure.config.ConfigManager;
import com.dits.novaassure.driverfactory.DriverFactory;
import java.net.URI;
import java.nio.file.*;
import java.time.Duration;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.testng.*;
import org.testng.annotations.*;

/** Isolated dev suite: does not register Jira/email publishing listeners. */
public class RepublicTestBase extends BaseTest {
    protected WebDriverWait wait;
    protected static final String ORIGIN = "https://app.dev.novaassure.com";

    @Override @BeforeClass(alwaysRun = true)
    public void browserSetUp() {
        prop = ConfigManager.loadProperties();
        prop.setProperty("url", ORIGIN + "/login");
        prop.setProperty("headless", System.getProperty("headless", "true"));
        driverFactory = new DriverFactory();
        driver = driverFactory.initDriver(prop);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        wait = new WebDriverWait(driver, Duration.ofSeconds(45));
    }

    protected void ready() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".global-loader-overlay")));
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void click(By by) {
        ready();
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    protected void login() {
        driver.get(ORIGIN + "/login");
        visible(By.cssSelector("input[type=email]")).sendKeys(required("email"));
        driver.findElement(By.cssSelector("input[type=password]")).sendKeys(required("password"));
        click(By.cssSelector("button[type=submit]"));
        wait.until(d -> !URI.create(d.getCurrentUrl()).getPath().equals("/login"));
        visible(By.cssSelector("app-header .navbar-customer-name, app-header img[alt='Customer Logo']"));
        ready();
        assertRepublic();
    }

    protected String required(String key) {
        String value = prop.getProperty(key);
        if(value == null || value.isBlank()) throw new IllegalStateException("Missing configuration: " + key);
        return value;
    }

    protected void assertRepublic() {
        Assert.assertEquals(URI.create(driver.getCurrentUrl()).getHost(), "app.dev.novaassure.com", "Dev host required");
        String branding = driver.findElement(By.cssSelector("app-header")).getText() + " "
            + driver.findElement(By.cssSelector("app-footer")).getText();
        Assert.assertTrue(branding.contains("Republic"), "Republic context required before running this suite");
    }

    protected void open(String path, String component) {
        driver.get(ORIGIN + path);
        ready();
        Assert.assertEquals(URI.create(driver.getCurrentUrl()).getPath(), path, "Unexpected redirect or denied route");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(component)));
        wait.until(d -> !d.findElement(By.cssSelector(component)).getText().isBlank());
        ready();
        assertRepublic();
        Assert.assertTrue(driver.findElements(By.cssSelector(".p-toast-message-error")).stream()
            .noneMatch(WebElement::isDisplayed), "Application displayed an error toast on " + path);
    }

    protected void switchPanel(boolean admin) {
        click(By.cssSelector(".user-menu"));
        click(By.xpath("//a[@role='menuitem'][.//span[normalize-space()='" + (admin ? "Admin" : "Switch to Customer") + "']]"));
        wait.until(d -> URI.create(d.getCurrentUrl()).getPath().startsWith("/admin/") == admin);
        ready();
    }

    @AfterMethod(alwaysRun = true)
    public void failureEvidence(ITestResult result) throws Exception {
        if (!result.isSuccess() && driver != null) {
            Path folder = Path.of("reports", "republic", "failures");
            Files.createDirectories(folder);
            Path target = folder.resolve(result.getMethod().getMethodName() + "-" + System.nanoTime() + ".png");
            Files.copy(((TakesScreenshot)driver).getScreenshotAs(OutputType.FILE).toPath(), target);
            Reporter.log("Failure screenshot: " + target.toAbsolutePath());
        }
    }
}
