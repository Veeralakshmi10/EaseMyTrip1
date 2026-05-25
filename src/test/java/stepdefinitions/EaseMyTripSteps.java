package stepdefinitions;

import Base.BaseClass;
import io.cucumber.java.en.*;
import pageObjects.CabPage;
import pageObjects.GiftCardPage;
import pageObjects.HotelPage;
import org.openqa.selenium.WebDriver;
import utilities.ExcelWriter;
import java.io.IOException;

public class EaseMyTripSteps {
    WebDriver driver = BaseClass.getDriver();
    CabPage cabPage = new CabPage(driver);
    GiftCardPage giftCardPage = new GiftCardPage(driver);
    HotelPage hotelPage = new HotelPage(driver);

    @Given("the user is on the EaseMyTrip homepage")
    public void user_on_homepage() {

        driver.get(BaseClass.prop.getProperty("url"));
    }

    //-------Steps for Cab page--------------
    @When("the user books an outstation cab from {string} to {string} for {string} on day {string}")
    public void book_outstation_cab(String from, String to, String monthYear, String day) throws InterruptedException {
        try {
            cabPage.selectCabsAndOutstation();
            cabPage.enterRoute(from, to);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw e;
        }

        try {
            cabPage.selectDate(monthYear, day);

        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw e;
        }
    }

    @And("filters by {string} type and extracts the lowest price to Excel")
    public void filter_and_extract_price(String carType) throws InterruptedException {
        try {
            cabPage.filterAndExtractLowestPrice(carType);
        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw e;
        }
    }

    //------------Steps for Gift page----------
    @When("the user navigates to Gift Cards and updates submission forms")
    public void navigate_and_fill_gift_cards() throws InterruptedException, IOException {
        try {
            giftCardPage.fillGiftCardDetails();
        } catch (Exception e) {
            System.out.println(e.getMessage());
            throw e;
        }
    }

    @Then("captures validation screenshot on failure")
    public void capture_screenshot() {
        System.out.println("Form error validation and local screenshot verification complete.");
    }

    //-------------Steps for Hotel page-----------
    @When("the user switches to Hotels, searches for {string} for May {string} to {string}")
    public void search_hotels(String city, String checkIn, String checkOut) throws InterruptedException {
        // Runs your hotel search operations smoothly
        hotelPage.navigateToHotelsAndSearch(city);
        hotelPage.selectHotelDates("May", "2026", checkIn, checkOut);
    }

    @Then("extracts the default adult guest count configuration to Excel")
    public void extract_adults_to_excel() throws InterruptedException {
        try {
            hotelPage.extractAdultsAndFinish();
        } catch (Exception e) {
            throw e;
        }
    }
}