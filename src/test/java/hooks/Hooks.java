package hooks;

import Base.BaseClass;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.WebDriver;
import utilities.ExcelWriter;

public class Hooks {
    private WebDriver driver;

    //Execute before each scenario
    @Before  //this annotation tells cucumber to run this method before each scenario
    public void setup() {
        // 1. Launch browser first
        driver = BaseClass.initDriver();

        // 2. Try writing to Excel. If it fails, it will just skip and won't crash your browser launch!
        ExcelWriter.logStatusByTestCaseId("TC_001", "PASS");
    }


    //Execute after each scenario
    @After
    public void tearDown(Scenario scenario) {

        String scenarioName = scenario.getName().toLowerCase();
        String status = scenario.isFailed() ? "FAIL" : "PASS";

        // CAB SCENARIO
        if (scenarioName.contains("cab")) {

            ExcelWriter.logStatusByTestCaseId("TC_002", status);
            ExcelWriter.logStatusByTestCaseId("TC_003", status);
            ExcelWriter.logStatusByTestCaseId("TC_004", status);
            ExcelWriter.logStatusByTestCaseId("TC_005", status);
        }

        // Gift Card
        else if (scenarioName.contains("gift card")) {

            ExcelWriter.logStatusByTestCaseId("TC_006", status);
        }

        // Hotel
        else if (scenarioName.contains("hotel")) {

            ExcelWriter.logStatusByTestCaseId("TC_007", status);
        }

        if (driver != null) {
            driver.quit();
        }
    }
}
