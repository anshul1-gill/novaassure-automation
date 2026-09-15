import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
import java.io.File;
import java.nio.file.Files;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import com.dits.novaassure.utilities.ElementUtils;

public class CheckAddUserBug {
    public static void main(String[] args) throws Exception {
        System.out.println("Starting Chrome...");
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless", "--window-size=1920,1080");
        WebDriver driver = new ChromeDriver(options);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        
        try {
            driver.get("https://fleet.dev.novaassure.com/login");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//input[@placeholder='Username']")))
                .sendKeys("admin@novamobility.com");
            driver.findElement(By.xpath("//input[@placeholder='Password']"))
                .sendKeys("Nova@123#");
            driver.findElement(By.xpath("//button[@type='submit']")).click();
            
            wait.until(ExpectedConditions.urlContains("/dashboard"));
            System.out.println("Logged in.");
            
            driver.get("https://fleet.dev.novaassure.com/admin/user");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[.//span[normalize-space()='Add User']]" ))).click();
            System.out.println("Clicked Add User.");
            
            Thread.sleep(3000);
            
            ElementUtils eu = new ElementUtils(driver);
            eu.setInputValueWithFallback(By.xpath("//input[@id='field-2']"), "BugCheck", "First");
            eu.setInputValueWithFallback(By.xpath("//input[@id='field-3']"), "User", "Last");
            eu.setInputValueWithFallback(By.xpath("//input[@id='field-4']"), "bugcheck" + System.currentTimeMillis() + "@test.com", "Email");
            
            // role
            driver.findElement(By.xpath("//p-dropdown[@id='roleId']")).click();
            Thread.sleep(1000);
            driver.findElements(By.xpath("//li[contains(@class,'p-dropdown-item')]")).get(0).click();
            
            // customer
            driver.findElement(By.xpath("//p-dropdown[@id='customerId']")).click();
            Thread.sleep(1000);
            driver.findElements(By.xpath("//li[contains(@class,'p-dropdown-item')]")).get(0).click();
            
            // other fields
            eu.setInputValueWithFallback(By.xpath("//input[@id='field-13']"), "Company", "Company");
            eu.setInputValueWithFallback(By.xpath("//input[@id='field-14']"), "1234567890", "Phone");
            eu.setInputValueWithFallback(By.xpath("//input[@id='field-15']"), "1234567890", "SMS");
            
            System.out.println("Submitting form...");
            driver.findElement(By.xpath("//button[@type='submit']")).click();
            
            System.out.println("Waiting 5 seconds for response...");
            Thread.sleep(5000);
            
            System.out.println("Current URL: " + driver.getCurrentUrl());
            File scrFile = ((TakesScreenshot)driver).getScreenshotAs(OutputType.FILE);
            Files.copy(scrFile.toPath(), new File("bugcheck_screenshot.png").toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Screenshot saved to bugcheck_screenshot.png");
            
        } finally {
            driver.quit();
        }
    }
}
