package com.dits.novaassure.driverfactory;

import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariDriver;

import com.dits.novaassure.config.ConfigManager;

public class DriverFactory {

    private static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    public WebDriver driver;
    public Properties prop;

    public static WebDriver getDriver() {
        return tlDriver.get();
    }

    public WebDriver initDriver(Properties prop) {
        String browserName = prop.getProperty("browser", "chrome").trim();
        boolean headless = Boolean.parseBoolean(prop.getProperty("headless", "false").trim());
        String remoteUrl = firstNonBlank(
                prop.getProperty("selenium.remoteUrl"),
                prop.getProperty("remote.url"),
                System.getenv("SELENIUM_REMOTE_URL"));

        if (remoteUrl != null) {
            driver = initRemoteDriver(remoteUrl, browserName, headless);
        } else if (browserName.equalsIgnoreCase("chrome")) {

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
            if (headless) {
                options.addArguments("--headless=new");
            }

            driver = new ChromeDriver(options);
            driver.manage().deleteAllCookies();

        } else if (browserName.equalsIgnoreCase("firefox")) {
            driver = new FirefoxDriver();
            driver.manage().deleteAllCookies();

        } else if (browserName.equalsIgnoreCase("safari")) {
            driver = new SafariDriver();

        } else if (browserName.equalsIgnoreCase("edge")) {
            EdgeOptions options = new EdgeOptions();
            if (headless) {
                options.addArguments("--headless=new");
            }
            driver = new EdgeDriver(options);
            driver.manage().deleteAllCookies();

        } else {
            throw new IllegalArgumentException("Browser not supported: " + browserName);
        }

        maximizeBrowserWindow();
        String targetUrl = prop.getProperty("url");
        if (targetUrl == null || targetUrl.trim().isEmpty()) {
            throw new IllegalStateException("Missing 'url' in automation configuration.");
        }
        driver.get(targetUrl.trim());

        tlDriver.set(driver);
        return driver;
    }

    private WebDriver initRemoteDriver(String remoteUrl, String browserName, boolean headless) {
        URL gridUrl;
        try {
            gridUrl = new URL(remoteUrl.trim());
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid Selenium remote URL: " + remoteUrl, e);
        }

        if (browserName.equalsIgnoreCase("chrome")) {
            Map<String, Object> prefs = new HashMap<>();
            prefs.put("profile.default_content_setting_values.geolocation", 2);

            ChromeOptions options = new ChromeOptions();
            options.setExperimentalOption("prefs", prefs);
            options.addArguments("--disable-notifications");
            options.addArguments("--disable-infobars");
            options.addArguments("--incognito");
            options.addArguments("--window-size=1920,1080");
            if (headless) {
                options.addArguments("--headless=new");
            }

            RemoteWebDriver remote = new RemoteWebDriver(gridUrl, options);
            remote.setFileDetector(new LocalFileDetector());
            remote.manage().deleteAllCookies();
            return remote;
        }

        if (browserName.equalsIgnoreCase("edge")) {
            EdgeOptions options = new EdgeOptions();
            options.addArguments("--window-size=1920,1080");
            if (headless) {
                options.addArguments("--headless=new");
            }

            RemoteWebDriver remote = new RemoteWebDriver(gridUrl, options);
            remote.setFileDetector(new LocalFileDetector());
            remote.manage().deleteAllCookies();
            return remote;
        }

        throw new IllegalArgumentException(
                "Remote execution currently supports 'chrome' and 'edge'. Browser requested: " + browserName);
    }

    private void maximizeBrowserWindow() {
        if (driver == null) return;

        driver.manage().window().maximize();
        try {
            if (GraphicsEnvironment.isHeadless()) {
                return;
            }
            java.awt.Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            driver.manage().window().setPosition(new Point(0, 0));
            driver.manage().window().setSize(new Dimension(screenSize.width, screenSize.height));
        } catch (Exception e) {
            System.out.println("Unable to resize browser window: " + e.getMessage());
        }
    }

    public Properties initProperties() {
        prop = ConfigManager.loadProperties();
        return prop;
    }

    public void updatePropertyValue(String key, String newValue) {
        Properties currentProperties = new Properties();
        Path configPath = ConfigManager.getActiveConfigPath();
        if (configPath == null) {
            configPath = ConfigManager.getDefaultWritableConfigPath();
        }

        try {
            if (configPath.getParent() != null) {
                Files.createDirectories(configPath.getParent());
            }
            if (Files.exists(configPath)) {
                try (InputStream inputStream = Files.newInputStream(configPath)) {
                    currentProperties.load(inputStream);
                }
            }

            currentProperties.setProperty(key, newValue);

            try (OutputStream outputStream = Files.newOutputStream(configPath)) {
                currentProperties.store(outputStream, "NovaAssure automation configuration");
            }
            prop = currentProperties;
        } catch (IOException e) {
            throw new IllegalStateException("Unable to update config property '" + key + "'", e);
        }
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return null;
    }
}
