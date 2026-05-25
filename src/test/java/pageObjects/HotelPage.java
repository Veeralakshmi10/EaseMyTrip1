package pageObjects;

import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager; //log4j
import org.apache.logging.log4j.Logger;

public class HotelPage {
    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;
    private Logger logger;

    // --- Page Factory Locators ---

    @FindBy(xpath = "//span[contains(text(),'Hotels')] | //a[contains(@href,'hotels')]")
    private WebElement hotelMenu;

    @FindBy(xpath = "//div[contains(@class,'htl_location')] | //span[@class='hp_city']")
    private WebElement cityContainer;

    @FindBy(xpath = "//input[@placeholder='Enter City Name, Location, or Specific hotel'] | //input[contains(@class,'input_htl_lo')]")
    private WebElement activeCityInput;

    @FindBy(xpath = "//li[contains(@class,'auto_sugg_list')]//div[@class='auto_sugg_tttl']")
    private List<WebElement> citySuggestions;

    @FindBy(id = "htl_dates")
    private WebElement hotelDatesField;

    @FindBy(xpath = "//select[contains(@class,'month')] | //div[contains(@class,'datepicker')]//select[1]")
    private WebElement monthDropdown;

    @FindBy(xpath = "//select[contains(@class,'year')] | //div[contains(@class,'datepicker')]//select[2]")
    private WebElement yearDropdown;

    @FindBy(xpath = "//*[@id='hdnroom'] | //div[contains(@class,'roomGuests')] | //span[contains(text(),'Rooms & Guests')]")
    private WebElement roomGuestsContainer;

    @FindBy(xpath = "//span[@id='txtAdults'] | //div[contains(@class,'room')]//span[text()='2' or contains(@class,'count')] | //input[@id='txtAdults']")
    private WebElement currentAdultsElement;

    @FindBy(xpath = "//a[text()='Done'] | //button[text()='Done'] | //span[text()='Done']")
    private WebElement doneBtn;

    @FindBy(xpath = "//a[@href='https://www.easemytrip.com/'] | //img[contains(@alt,'EaseMyTrip')]")
    private WebElement homeLogo;

    // --- Constructor ---
    public HotelPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.js = (JavascriptExecutor) driver;
        this.logger = LogManager.getLogger(this.getClass());

        PageFactory.initElements(driver, this);
    }

    // --- Action Methods ---

    public void navigateToHotelsAndSearch(String city) throws InterruptedException {
        logger.info("Hotel page automation started...");
        logger.info("Navigate to hotel page..");

        driver.get("https://www.easemytrip.com/");
        Thread.sleep(2000);

        wait.until(ExpectedConditions.elementToBeClickable(hotelMenu));
        js.executeScript("arguments[0].click();", hotelMenu);

        wait.until(ExpectedConditions.elementToBeClickable(cityContainer));
        js.executeScript("arguments[0].click();", cityContainer);
        Thread.sleep(1500);

        wait.until(ExpectedConditions.visibilityOf(activeCityInput));
        activeCityInput.clear();
        activeCityInput.sendKeys(city);
        Thread.sleep(2500);

        try {
            wait.until(ExpectedConditions.visibilityOfAllElements(citySuggestions));

            boolean found = false;

            for (WebElement option : citySuggestions) {
                String text = option.getText().trim();

                // ✅ FIX: use contains instead of equalsIgnoreCase
                if (text.toLowerCase().contains(city.toLowerCase())) {
                    js.executeScript("arguments[0].click();", option);
                    found = true;
                    break;
                }
            }

            if (!found) {
                logger.warn("City not found in suggestions, selecting manually");

                activeCityInput.clear();
                activeCityInput.sendKeys(city);
                Thread.sleep(1500);

                // ✅ FIX: get suggestions again and try partial match
                List<WebElement> suggestions = driver.findElements(
                        By.xpath("//li[contains(@class,'auto_sugg_list')]//div[@class='auto_sugg_tttl']")
                );

                boolean matched = false;

                for (WebElement option : suggestions) {
                    String text = option.getText().trim().toLowerCase();

                    if (text.contains(city.toLowerCase())) {
                        js.executeScript("arguments[0].click();", option);
                        matched = true;
                        break;
                    }
                }

                // ✅ FIX: if still not matched → just press ENTER (NO DOWN)
                if (!matched) {
                    activeCityInput.sendKeys(Keys.ENTER);
                }
            }

        } catch (TimeoutException e) {
            logger.warn("Suggestions not visible → fallback triggered");

            activeCityInput.clear();
            activeCityInput.sendKeys(city);
            Thread.sleep(1500);

            // ✅ FIX: removed DOWN key → prevents wrong selection like "mandya"
            activeCityInput.sendKeys(Keys.ENTER);
        }
    }

    public void selectHotelDates(String month, String year, String checkIn, String checkOut) throws InterruptedException {
        logger.info("Set the date and time..");

        Thread.sleep(1500);
        wait.until(ExpectedConditions.elementToBeClickable(hotelDatesField));
        js.executeScript("arguments[0].click();", hotelDatesField);
        Thread.sleep(1500);

        wait.until(ExpectedConditions.visibilityOf(monthDropdown));
        new Select(monthDropdown).selectByVisibleText(month);

        wait.until(ExpectedConditions.visibilityOf(yearDropdown));
        new Select(yearDropdown).selectByVisibleText(year);
        Thread.sleep(1000);

        WebElement checkInElement = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'ui-datepicker')]//td[@data-handler='selectDay']//a[text()='" + checkIn + "'] | //a[text()='" + checkIn + "']")));
        js.executeScript("arguments[0].click();", checkInElement);
        Thread.sleep(1000);

        WebElement checkOutElement = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'ui-datepicker')]//td[@data-handler='selectDay']//a[text()='" + checkOut + "'] | //a[text()='" + checkOut + "']")));
        js.executeScript("arguments[0].click();", checkOutElement);
    }

    public void extractAdultsAndFinish() throws InterruptedException {
        logger.info("Extract the number of adults..");

        Thread.sleep(1500);
        wait.until(ExpectedConditions.elementToBeClickable(roomGuestsContainer));
        js.executeScript("arguments[0].click();", roomGuestsContainer);
        Thread.sleep(1500);

        List<Integer> adultsCountList = new ArrayList<>();
        wait.until(ExpectedConditions.visibilityOf(currentAdultsElement));

        String textValue = currentAdultsElement.getText().trim();
        if (textValue.isEmpty()) {
            textValue = currentAdultsElement.getAttribute("value");
        }

        int currentAdultsCount = Integer.parseInt(textValue.replaceAll("[^0-9]", ""));
        adultsCountList.add(currentAdultsCount);

        System.out.println("Extracted List for Adult Persons: " + adultsCountList);

        wait.until(ExpectedConditions.elementToBeClickable(doneBtn));
        js.executeScript("arguments[0].click();", doneBtn);
        Thread.sleep(2000);

        try {
            js.executeScript("arguments[0].click();", homeLogo);
        } catch (Exception e) {
            driver.get("https://www.easemytrip.com/");
        }

        System.out.println("Hotel verification complete.");
        logger.info("Hotel page automation done...");
    }
}
