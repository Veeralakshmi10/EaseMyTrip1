package pageObjects;

import Base.BaseClass;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.*;
import org.openqa.selenium.support.ui.*;

import java.io.File;
import java.io.IOException;


public class GiftCardPage {

    // =========================
    // 1. Constructor
    // =========================

    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;
    private Logger logger;

    public GiftCardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = BaseClass.getWait();
        this.js = BaseClass.getJs();
        this.logger = BaseClass.getLogger();
        PageFactory.initElements(driver, this); //  initialize PageFactory
    }

    // =========================
    // 2. Locators (PageFactory)
    // =========================

    @FindBy(xpath = "//span[text()='More']")
    private WebElement more;

    @FindBy(xpath = "//span[contains(text(),'Gift Card')]")
    private WebElement giftCard;

    @FindBy(xpath = "//div[@class='crdmgmn']")
    private WebElement giftCardOption;

    @FindBy(xpath = "//*[text()='Select Gift Card Category ']")
    private WebElement formSection;

    @FindBy(xpath = "//input[contains(@placeholder,'Min')] | //input[contains(@ng-model,'User.Amount')]")
    private WebElement denomination;

    @FindBy(xpath = "//select[contains(@class,'drp_dwn')]")
    private WebElement quantityDropdown;

    @FindBy(xpath = "//span[contains(@class,'checkmark')]")
    private WebElement checkbox;

    @FindBy(xpath = "//*[@id=\"Strtfrm\"]/div[1]/div[2]/div[5]/div[1]/input")
    private WebElement submitButton;

    // =========================
    // 3. Action Methods
    // =========================

    public void fillGiftCardDetails() throws InterruptedException, IOException {

        logger.info("Giftcard page automation started...");
        logger.info("Fill out all details on the gift card..");

        Thread.sleep(3000);

        wait.until(ExpectedConditions.visibilityOf(more));
        new Actions(driver).moveToElement(more).perform();

        wait.until(ExpectedConditions.elementToBeClickable(giftCard));
        js.executeScript("arguments[0].click();", giftCard);

        Thread.sleep(3000);

        js.executeScript("window.scrollBy(0,700)", "");
        giftCardOption.click();

        wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//*[text()=\"Select Gift Card Category \"]")));
        js.executeScript("arguments[0].scrollIntoView(true);", formSection);

        wait.until(ExpectedConditions.visibilityOf(denomination));
        denomination.click();
        denomination.clear();
        denomination.sendKeys("5000");

        Select dropdown = new Select(quantityDropdown);
        dropdown.selectByVisibleText("2");

        js.executeScript("arguments[0].click();", checkbox);

        sendText("//*[@id=\"Strtfrm\"]/div[1]/div[2]/div[4]/div[1]/div[1]/input", BaseClass.prop.getProperty("senderName"));
        sendText("//*[@id=\"txtEmailId\"]", BaseClass.prop.getProperty("senderEmail"));
        sendText("//*[@id=\"Strtfrm\"]/div[1]/div[2]/div[4]/div[1]/div[3]/input", BaseClass.prop.getProperty("senderPhoneNo"));
        sendText("//*[@id=\"rcnm\"]", BaseClass.prop.getProperty("receiverName"));
        sendText("//*[@id=\"rceml\"]", BaseClass.prop.getProperty("receiverEmail"));
        sendText("//*[@id=\"rcteml\"]", BaseClass.prop.getProperty("receiverConfEmail"));
        sendText("//*[@id=\"rcephn\"]", BaseClass.prop.getProperty("receiverPhoneNo"));

        wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();

        File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        FileHandler.copy(src, new File("Errormessage.png"));

        logger.info("Giftcard page automation done...");
    }

    private void sendText(String xpath, String value) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));
        element.clear();
        element.sendKeys(value);
        logger.info("Giftcard page automation done...");
    }
}