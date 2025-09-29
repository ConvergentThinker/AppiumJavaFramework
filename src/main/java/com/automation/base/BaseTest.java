package com.automation.base;

import com.automation.config.ConfigManager;
import com.automation.utils.ExtentManager;
import com.aventstack.extentreports.ExtentTest;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

/**
 * Base Test class that all test classes should extend
 */
public class BaseTest {
    private static final Logger logger = LogManager.getLogger(BaseTest.class);
    protected static ConfigManager configManager;
    protected AppiumDriver driver;
    protected ExtentTest test;

    @BeforeSuite
    public void setUpSuite() {
        logger.info("Setting up test suite");
        configManager = ConfigManager.getInstance();
        ExtentManager.createInstance();
    }

    @BeforeMethod
    public void setUp() {
        logger.info("Setting up test method");
        DriverManager.createDriver();
        driver = DriverManager.getDriver();
        
        // Create ExtentTest instance for reporting
        String testName = this.getClass().getSimpleName();
        test = ExtentManager.createTest(testName);
        logger.info("Test setup completed for: " + testName);
    }

    @AfterMethod
    public void tearDown() {
        logger.info("Tearing down test method");
        
        try {
            if (driver != null) {
                DriverManager.quitDriver();
            }
        } catch (Exception e) {
            logger.error("Error during teardown: " + e.getMessage(), e);
        }
        
        ExtentManager.flush();
        logger.info("Test teardown completed");
    }

    protected void logInfo(String message) {
        logger.info(message);
        if (test != null) {
            test.info(message);
        }
    }

    protected void logError(String message) {
        logger.error(message);
        if (test != null) {
            test.fail(message);
        }
    }
}