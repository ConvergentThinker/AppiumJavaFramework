package com.automation.base;

import com.automation.config.ConfigManager;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.remote.DesiredCapabilities;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

/**
 * Driver Manager for creating and managing Appium WebDriver instances
 */
public class DriverManager {
    private static final Logger logger = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<AppiumDriver> driverThreadLocal = new ThreadLocal<>();
    private static ConfigManager configManager = ConfigManager.getInstance();

    public static synchronized void createDriver() {
        if (driverThreadLocal.get() != null) {
            logger.info("Driver already exists for thread: " + Thread.currentThread().getId());
            return;
        }

        try {
            String platform = configManager.getPlatform();
            logger.info("Creating driver for platform: " + platform);

            AppiumDriver driver = createDriverForPlatform(platform);
            setImplicitWait(driver);
            driverThreadLocal.set(driver);
            logger.info("Driver created successfully for thread: " + Thread.currentThread().getId());

        } catch (Exception e) {
            logger.error("Failed to create driver: " + e.getMessage(), e);
            throw new RuntimeException("Failed to create driver", e);
        }
    }

    private static AppiumDriver createDriverForPlatform(String platform) throws MalformedURLException {
        DesiredCapabilities capabilities = buildCapabilities(platform);
        String serverUrl = configManager.getCapability("appiumServerUrl");
        URL url = new URL(serverUrl);

        switch (platform.toLowerCase()) {
            case "android":
                return new AndroidDriver(url, capabilities);
            case "ios":
                return new IOSDriver(url, capabilities);
            default:
                throw new IllegalArgumentException("Unsupported platform: " + platform);
        }
    }

    private static DesiredCapabilities buildCapabilities(String platform) {
        DesiredCapabilities capabilities = new DesiredCapabilities();
        
        // Common capabilities
        capabilities.setCapability("platformName", configManager.getCapability("platformName"));
        capabilities.setCapability("automationName", configManager.getCapability("automationName"));
        capabilities.setCapability("deviceName", configManager.getCapability("deviceName"));
        capabilities.setCapability("platformVersion", configManager.getCapability("platformVersion"));
        capabilities.setCapability("noReset", configManager.getCapabilityAsBoolean("noReset", false));
        capabilities.setCapability("fullReset", configManager.getCapabilityAsBoolean("fullReset", false));
        capabilities.setCapability("newCommandTimeout", configManager.getCapabilityAsInt("newCommandTimeout", 300));

        // Platform-specific capabilities
        switch (platform.toLowerCase()) {
            case "android":
                capabilities.setCapability("appPackage", configManager.getCapability("appPackage"));
                capabilities.setCapability("appActivity", configManager.getCapability("appActivity"));
                break;
            case "ios":
                capabilities.setCapability("bundleId", configManager.getCapability("bundleId"));
                break;
        }

        logger.info("Capabilities built for platform: " + platform);
        return capabilities;
    }

    private static void setImplicitWait(AppiumDriver driver) {
        int implicitWait = configManager.getCapabilityAsInt("implicitWaitTimeout", 10);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
        logger.info("Implicit wait set to: " + implicitWait + " seconds");
    }

    public static AppiumDriver getDriver() {
        AppiumDriver driver = driverThreadLocal.get();
        if (driver == null) {
            logger.warn("Driver not found for thread: " + Thread.currentThread().getId());
            throw new RuntimeException("Driver not initialized. Call createDriver() first.");
        }
        return driver;
    }

    public static synchronized void quitDriver() {
        AppiumDriver driver = driverThreadLocal.get();
        if (driver != null) {
            try {
                driver.quit();
                logger.info("Driver quit successfully for thread: " + Thread.currentThread().getId());
            } catch (Exception e) {
                logger.error("Error while quitting driver: " + e.getMessage(), e);
            } finally {
                driverThreadLocal.remove();
            }
        } else {
            logger.info("No driver to quit for thread: " + Thread.currentThread().getId());
        }
    }

    public static boolean isDriverActive() {
        return driverThreadLocal.get() != null;
    }
}