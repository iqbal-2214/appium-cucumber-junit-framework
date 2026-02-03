package utils;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

public class DriverFactory {
    private static final Logger logger = LogManager.getLogger(DriverFactory.class);
    private static final ThreadLocal<AppiumDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverFactory() {}

    public static void initializeDriver() {
        String platformName = ConfigLoader.getInstance().getProperty("platform.name", "android").toLowerCase();
        initializeDriver(platformName);
    }

    public static void initializeDriver(String platformName) {
        AppiumDriver driver;
        String serverUrl = ConfigLoader.getInstance().getProperty("appium.server.url");

        try {
            switch (platformName.toLowerCase()) {
                case "android":
                    UiAutomator2Options androidOptions = new UiAutomator2Options();
                    androidOptions.setPlatformName("Android");
                    androidOptions.setAutomationName(ConfigLoader.getInstance().getProperty("android.automationName"));
                    androidOptions.setDeviceName(ConfigLoader.getInstance().getProperty("android.deviceName"));
                    androidOptions.setAppPackage(ConfigLoader.getInstance().getProperty("android.appPackage"));
                    androidOptions.setAppActivity(ConfigLoader.getInstance().getProperty("android.appActivity"));
                    // Add other capabilities as needed
                    
                    driver = new AndroidDriver(URI.create(serverUrl).toURL(), androidOptions);
                    break;
                
                case "ios":
                    XCUITestOptions iosOptions = new XCUITestOptions();
                    iosOptions.setPlatformName("iOS");
                    iosOptions.setAutomationName(ConfigLoader.getInstance().getProperty("ios.automationName"));
                    // Optional Device Name if needed, but UDID is more specific for real devices
                    if (ConfigLoader.getInstance().getProperty("ios.deviceName") != null) {
                         iosOptions.setDeviceName(ConfigLoader.getInstance().getProperty("ios.deviceName"));
                    }
                    iosOptions.setBundleId(ConfigLoader.getInstance().getProperty("ios.bundleId"));
                    
                    // Real Device & Signing
                    if (ConfigLoader.getInstance().getProperty("ios.udid") != null) {
                        iosOptions.setUdid(ConfigLoader.getInstance().getProperty("ios.udid"));
                    }
                    if (ConfigLoader.getInstance().getProperty("ios.xcodeSigningId") != null) {
                        iosOptions.setCapability("xcodeSigningId", ConfigLoader.getInstance().getProperty("ios.xcodeSigningId"));
                    }
                    if (ConfigLoader.getInstance().getProperty("ios.xcodeOrgId") != null) {
                        iosOptions.setCapability("xcodeOrgId", ConfigLoader.getInstance().getProperty("ios.xcodeOrgId"));
                    }

                    // WDA Config
                    if (ConfigLoader.getInstance().getProperty("ios.updatedWdaBundleId") != null) {
                        iosOptions.setUpdatedWdaBundleId(ConfigLoader.getInstance().getProperty("ios.updatedWdaBundleId"));
                    }
                    if (ConfigLoader.getInstance().getProperty("ios.wdaLocalPort") != null) {
                        iosOptions.setWdaLocalPort(Integer.parseInt(ConfigLoader.getInstance().getProperty("ios.wdaLocalPort")));
                    }
                    
                    // Common Capabilities
                    if (ConfigLoader.getInstance().getProperty("noReset") != null) {
                        iosOptions.setNoReset(Boolean.parseBoolean(ConfigLoader.getInstance().getProperty("noReset")));
                    }
                    if (ConfigLoader.getInstance().getProperty("fullReset") != null) {
                        iosOptions.setFullReset(Boolean.parseBoolean(ConfigLoader.getInstance().getProperty("fullReset")));
                    }

                    driver = new IOSDriver(URI.create(serverUrl).toURL(), iosOptions);
                    break;
                    
                default:
                    throw new IllegalArgumentException("Invalid platform name: " + platformName);
            }
            
            int implicitWait = Integer.parseInt(ConfigLoader.getInstance().getProperty("implicit.wait", "10"));
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
            
            driverThreadLocal.set(driver);
            logger.info("Driver initialized for platform: " + platformName);

        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Appium Server URL", e);
        }
    }

    public static AppiumDriver getDriver() {
        return driverThreadLocal.get();
    }

    public static void quitDriver() {
        if (getDriver() != null) {
            getDriver().quit();
            driverThreadLocal.remove();
            logger.info("Driver quit and removed from ThreadLocal");
        }
    }
}
