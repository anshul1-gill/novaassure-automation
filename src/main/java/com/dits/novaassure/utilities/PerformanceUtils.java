package com.dits.novaassure.utilities;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public class PerformanceUtils {

    private WebDriver driver;

    public PerformanceUtils(WebDriver driver) {
        this.driver = driver;
    }

    public long getPageLoadTimeInSeconds() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            long loadTime = (long) js.executeScript(
                    "return (window.performance.timing.loadEventEnd - window.performance.timing.navigationStart)");
            return loadTime / 1000;
        } catch (Exception e) {
            return -1;
        }
    }

    public long getDomContentLoadTimeInSeconds() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            long domTime = (long) js.executeScript(
                    "return (window.performance.timing.domContentLoadedEventEnd - window.performance.timing.navigationStart)");
            return domTime / 1000;
        } catch (Exception e) {
            return -1;
        }
    }
}
