package com.dits.novaassure.base;

import java.util.Properties;

import com.dits.novaassure.utilities.PerformanceUtils;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.asserts.SoftAssert;

import com.dits.novaassure.driverfactory.DriverFactory;
import com.dits.novaassure.pages.LoginPage;
import com.dits.novaassure.pages.DashboardPage;
import com.dits.novaassure.utilities.ElementUtils;

public class BaseTest {

    public DriverFactory driverFactory;
    public Properties prop;
    public WebDriver driver;
    public SoftAssert softAssert;
    public LoginPage loginPage;
    public DashboardPage dashboardPage;
    public ElementUtils elementUtils;
    public PerformanceUtils performanceUtils;

    @BeforeClass
    public void browserSetUp() {
        driverFactory = new DriverFactory();
        prop = driverFactory.initProperties();
        driver = driverFactory.initDriver(prop);
        loginPage = new LoginPage(driver);
        softAssert = new SoftAssert();
        elementUtils = new ElementUtils(driver);
        performanceUtils = new PerformanceUtils(driver);
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    public void captureAndLogPagePerformance(String pageName) {
        long pageLoadTime = performanceUtils.getPageLoadTimeInSeconds();
        long domLoadTime = performanceUtils.getDomContentLoadTimeInSeconds();

        System.out.println("=======================================");
        System.out.println("📊 PAGE PERFORMANCE METRICS");
        System.out.println("📄 Page Name      : " + pageName);
        System.out.println("⏱ Page Load Time : " + pageLoadTime + " sec");
        System.out.println("⚙ DOM Load Time  : " + domLoadTime + " sec");

        if (pageLoadTime <= 3) {
            System.out.println("✅ STATUS : PASS (Fast Rendering)");
        } else if (pageLoadTime <= 6) {
            System.out.println("⚠️ STATUS : WARNING (Needs Optimization)");
        } else {
            System.out.println("❌ STATUS : FAIL (Critical Performance Issue)");
        }
        System.out.println("=======================================");
    }
}
