import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;

public class CheckAddUserBug2 {
    public static void main(String[] args) throws Exception {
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
            
            driver.get("https://fleet.dev.novaassure.com/admin/user");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[.//span[normalize-space()='Add User']]" ))).click();
            Thread.sleep(3000);
            
            System.out.println("Form displayed? " + driver.findElements(By.xpath("//form")).size());
            
            // set inputs using JS
            org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
            js.executeScript("arguments[0].value='BugCheck'; arguments[0].dispatchEvent(new Event('input'));", driver.findElement(By.xpath("//input[@id='field-2']")));
            js.executeScript("arguments[0].value='User'; arguments[0].dispatchEvent(new Event('input'));", driver.findElement(By.xpath("//input[@id='field-3']")));
            js.executeScript("arguments[0].value='bugcheck" + System.currentTimeMillis() + "@test.com'; arguments[0].dispatchEvent(new Event('input'));", driver.findElement(By.xpath("//input[@id='field-4']")));
            
            // Select Role and Customer (assuming default selection or first option is needed, let's just use JS to click)
            driver.findElement(By.xpath("//p-dropdown[@id='roleId']")).click();
            Thread.sleep(1000);
            driver.findElements(By.xpath("//li[contains(@class,'p-dropdown-item')]")).get(0).click();
            
            driver.findElement(By.xpath("//p-dropdown[@id='customerId']")).click();
            Thread.sleep(1000);
            driver.findElements(By.xpath("//li[contains(@class,'p-dropdown-item')]")).get(0).click();
            
            js.executeScript("arguments[0].value='Company'; arguments[0].dispatchEvent(new Event('input'));", driver.findElement(By.xpath("//input[@id='field-13']")));
            js.executeScript("arguments[0].value='1234567890'; arguments[0].dispatchEvent(new Event('input'));", driver.findElement(By.xpath("//input[@id='field-14']")));
            js.executeScript("arguments[0].value='1234567890'; arguments[0].dispatchEvent(new Event('input'));", driver.findElement(By.xpath("//input[@id='field-15']")));
            
            driver.findElement(By.xpath("//button[@type='submit']")).click();
            Thread.sleep(5000);
            
            System.out.println("Final URL: " + driver.getCurrentUrl());
            System.out.println("Form still visible? " + driver.findElement(By.xpath("//form")).isDisplayed());
            
        } finally {
            driver.quit();
        }
    }
}
