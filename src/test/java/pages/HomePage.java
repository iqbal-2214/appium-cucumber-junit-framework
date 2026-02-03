package pages;

import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import org.openqa.selenium.WebElement;

public class HomePage extends BasePage {

    @AndroidFindBy(xpath = "//android.widget.TextView[@text='PRODUCTS']")
    @iOSXCUITFindBy(xpath = "//XCUIElementTypeStaticText[@name='PRODUCTS']")
    private WebElement productTitle;

    public boolean isProductTitleDisplayed() {
        try {
            waitForVisibility(productTitle);
            return productTitle.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
