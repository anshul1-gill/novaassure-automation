package com.dits.novaassure.driverfactory;

import java.awt.Toolkit;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.safari.SafariDriver;

public class DriverFactory {

    private static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    public WebDriver driver;
    public Properties prop;
    private String filePath = "./src/test/resource/config/config.properties";

    public static WebDriver getDriver() {
        return tlDriver.get();
    }

    public WebDriver initDriver(Properties prop) {
        String browserName = prop.getProperty("browser").trim();

        if (browserName.equalsIgnoreCase("chrome")) {

            Map<String, Object> prefs = new HashMap<>();
            prefs.put("profile.default_content_setting_values.geolocation", 2);

            ChromeOptions options = new ChromeOptions();
            options.setExperimentalOption("prefs", prefs);

            options.addArguments("--start-maximized");
            options.addArguments("--window-position=0,0");
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--disable-notifications");
            options.addArguments("--disable-infobars");
            options.addArguments("--incognito");

            driver = new ChromeDriver(options);
            driver.manage().deleteAllCookies();

        } else if (browserName.equalsIgnoreCase("firefox")) {
            driver = new FirefoxDriver();
            driver.manage().deleteAllCookies();

        } else if (browserName.equalsIgnoreCase("safari")) {
            driver = new SafariDriver();

        } else if (browserName.equalsIgnoreCase("edge")) {
            driver = new EdgeDriver();
            driver.manage().deleteAllCookies();

        } else {
            System.out.println("Browser not supported: " + browserName);
        }

        maximizeBrowserWindow();
        driver.get(prop.getProperty("url").trim());

        tlDriver.set(driver);
        return driver;
    }

    private void maximizeBrowserWindow() {
        if (driver == null) return;

        driver.manage().window().maximize();
        try {
            java.awt.Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            driver.manage().window().setPosition(new Point(0, 0));
            driver.manage().window().setSize(new Dimension(screenSize.width, screenSize.height));
        } catch (Exception e) {
            System.out.println("Unable to resize browser window: " + e.getMessage());
        }
    }

    public Properties initProperties() {
        prop = new Properties();
        try {
            FileInputStream fis = new FileInputStream(filePath);
            prop.load(fis);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return prop;
    }

    public void updatePropertyValue(String key, String newValue) {
        try {
            FileInputStream fis = new FileInputStream(filePath);
            prop.load(fis);
            fis.close();

            prop.setProperty(key, newValue);

            FileOutputStream fos = new FileOutputStream(filePath);
            prop.store(fos, null);
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
