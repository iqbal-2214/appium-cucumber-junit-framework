package hooks;

import utils.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter;
import utils.ConfigLoader;

public class Hooks {

    @Before
    public void setup(Scenario scenario) {
        String platform = ConfigLoader.getInstance().getProperty("platform.name");
        String platformName = (platform != null ? platform.toUpperCase() : "UNKNOWN");
        scenario.log("Executing on Platform: " + platformName);
        ExtentCucumberAdapter.getCurrentScenario().assignDevice(platformName);
        DriverFactory.initializeDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        if (DriverFactory.getDriver() != null) {
            if (scenario.isFailed()) {
                final byte[] screenshot = ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", "Screenshot on Failure");
            }
            DriverFactory.quitDriver();
        }
    }
}
