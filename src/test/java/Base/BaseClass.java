package Base;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

public class BaseClass {

    public static WebDriver driver;
    public static Properties prop;
    public static WebDriverWait wait;
    public static JavascriptExecutor js;
    public static Logger logger = LogManager.getLogger(BaseClass.class); // correct

    public static WebDriver initDriver() {

        prop = new Properties();

        // Load config file
        try {

            FileInputStream fis = new FileInputStream(System.getProperty("user.dir")
                    + "/src/test/resources/config.properties");
            prop.load(fis);
        } catch (IOException e) {
            System.out.println("Could not load config.properties file: " + e.getMessage());
        }

        // Chrome options
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");

        // Initialize driver FIRST
        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        // Now initialize these AFTER driver is created
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        js = (JavascriptExecutor) driver;

        return driver;
    }

    public static WebDriver getDriver() {
        return driver;
    }

    public static WebDriverWait getWait() {
        return wait;
    }

    public static JavascriptExecutor getJs() {
        return js;
    }

    public static Logger getLogger() {
        return logger;
    }
}
