package pageObjects;

import org.apache.logging.log4j.LogManager; //log4j
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class CabPage {
    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;
    private Logger logger;

    @FindBy(xpath = "//span[@class='meuicowidth cabmenuico']")
    private WebElement cabsMenu;

    @FindBy(id = "li2")
    private WebElement outstationTab;

    @FindBy(id = "sourceName")
    private WebElement sourceField;

    @FindBy(id = "a_FromSector_show")
    private WebElement sourceInput;

    @FindBy(xpath = "//div[@class=\"w_85\"]")
    private WebElement fromSugg;

    @FindBy(id = "destinationName")
    private WebElement destField;

    @FindBy(id = "a_ToSector_show")
    private WebElement destInput;

    @FindBy(xpath = "//div[@class='auto_sugg_tttl']")
    private WebElement toSugg;

    @FindBy(id = "datepicker")
    private WebElement datePicker;

    @FindBy(xpath = "//div[@class='ui-datepicker-title']")
    private WebElement currentMonthText;

    @FindBy(xpath = "//span[text()='Next']")
    private WebElement nextMonthBtn;

    public CabPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.js = (JavascriptExecutor) driver;
        this.logger = LogManager.getLogger(this.getClass());
        PageFactory.initElements(driver, this);
    }

    public void selectCabsAndOutstation() {
        try {
            logger.info("Cab page automation started..");

            js.executeScript("arguments[0].click();",
                    wait.until(ExpectedConditions.elementToBeClickable(cabsMenu)));

            js.executeScript("arguments[0].click();",
                    wait.until(ExpectedConditions.elementToBeClickable(outstationTab)));

        } catch (Exception e) {
            logger.error("Error in selecting cab and outstation: " + e.getMessage());
            throw e;
        }
    }

    public void enterRoute(String from, String to) throws InterruptedException {
        try {
            logger.info("Enter Source and Destination");

            js.executeScript("arguments[0].click();", sourceField);
            sourceInput.sendKeys(from);
            Thread.sleep(1500);

            js.executeScript("arguments[0].click();",
                    wait.until(ExpectedConditions.elementToBeClickable(fromSugg)));

            js.executeScript("arguments[0].click();", destField);
            destInput.sendKeys(to);
            Thread.sleep(1500);

            js.executeScript("arguments[0].click();",
                    wait.until(ExpectedConditions.elementToBeClickable(toSugg)));

        } catch (Exception e) {
            logger.error("Error in entering route: " + e.getMessage());
            throw e;
        }
    }

    public void selectDate(String targetMonthYear, String day) {
        try {
            logger.info("Select the pickup date and timing...");
            js.executeScript("arguments[0].click();", datePicker);

            while (true) {
                String month = currentMonthText.getText();
                if (month.contains(targetMonthYear)) break;
                js.executeScript("arguments[0].click();", nextMonthBtn);
            }

            WebElement targetDay = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//*[text()='" + day + "']")));
            js.executeScript("arguments[0].click();", targetDay);

            try {
                Thread.sleep(1000);

                WebElement fourHr = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//*[text()='8 Hr.']")));
                js.executeScript("arguments[0].click();", fourHr);

                WebElement fifteenMin = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//*[text()='15 Min.']")));
                js.executeScript("arguments[0].click();", fifteenMin);

                WebElement done1 = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//*[text()='Done']")));
                js.executeScript("arguments[0].click();", done1);

                WebElement pmOpt = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//*[text()='PM']")));
                js.executeScript("arguments[0].click();", pmOpt);

                WebElement finalDone = wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.xpath("//div[contains(@onclick,'Done')]")));
                js.executeScript("arguments[0].click();", finalDone);

            } catch (Exception inner) {
                logger.warn("Time picker fallback triggered");
            }

            WebElement searchBtn = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//div[contains(@onclick,'GetList')]")));
            js.executeScript("arguments[0].click();", searchBtn);

        } catch (Exception e) {
            logger.error("Error in selecting date: " + e.getMessage());
            throw e;
        }
    }

    public void filterAndExtractLowestPrice(String carType) throws InterruptedException {
        try {
            logger.info("Filter and extract lowest price");

            try {
                wait.until(ExpectedConditions.or(
                        ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@class,'cabFare')]")),
                        ExpectedConditions.presenceOfElementLocated(By.xpath("//*[contains(text(),'no cab')]"))
                ));
            } catch (Exception e) {
                logger.warn("Timeout waiting for results");
            }

            // ✅ SUV FIX (unchanged logic)
            WebElement carCheckbox = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@id='" + carType.toLowerCase() + "']/ancestor::label")
            ));
            js.executeScript("arguments[0].click();", carCheckbox);

            Thread.sleep(1000);

            WebElement moreOptions = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//*[contains(text(),'Options')]")));
            js.executeScript("arguments[0].scrollIntoView(true);", moreOptions);
            js.executeScript("arguments[0].click();", moreOptions);

            Thread.sleep(2000);

            List<WebElement> prices = driver.findElements(
                    By.xpath("//div[contains(@class,'cabFare')]"));

            int minPrice = Integer.MAX_VALUE;

            for (WebElement price : prices) {
                try {
                    String text = price.getText().replaceAll("[^0-9]", "");
                    if (!text.isEmpty()) {
                        int val = Integer.parseInt(text);
                        if (val > 2000 && val < minPrice) {
                            minPrice = val;
                        }
                    }
                } catch (Exception inner) {
                    logger.warn("Skipping invalid price element");
                }
            }

            System.out.println("✅ Lowest SUV price: ₹ " + minPrice);
            logger.info("Cab automation done");

        } catch (Exception e) {
            logger.error("Error in filtering or extracting price: " + e.getMessage());
            throw e;
        }
    }
}
