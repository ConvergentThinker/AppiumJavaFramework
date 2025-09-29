package com.automation.pages;

import com.automation.utils.WaitHelper;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.MobileElement;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import java.time.Duration;

/**
 * Base Page class that all page objects should extend
 */
public abstract class BasePage {
    protected static final Logger logger = LogManager.getLogger(BasePage.class);
    protected AppiumDriver driver;
    protected WaitHelper waitHelper;

    public BasePage(AppiumDriver driver) {
        this.driver = driver;
        this.waitHelper = new WaitHelper(driver);
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
    }

    /**
     * Click on element with wait
     */
    protected void clickElement(By locator) {
        logger.info("Clicking on element: " + locator);
        WebElement element = waitHelper.waitForElementToBeClickable(locator);
        element.click();
    }

    /**
     * Enter text in element
     */
    protected void enterText(By locator, String text) {
        logger.info("Entering text '" + text + "' in element: " + locator);
        WebElement element = waitHelper.waitForElementToBeVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Get text from element
     */
    protected String getElementText(By locator) {
        logger.info("Getting text from element: " + locator);
        WebElement element = waitHelper.waitForElementToBeVisible(locator);
        return element.getText();
    }

    /**
     * Check if element is displayed
     */
    protected boolean isElementDisplayed(By locator) {
        try {
            WebElement element = waitHelper.waitForElementToBeVisible(locator);
            return element.isDisplayed();
        } catch (Exception e) {
            logger.warn("Element not displayed: " + locator);
            return false;
        }
    }

    /**
     * Scroll to element (platform-specific implementation can be added)
     */
    protected void scrollToElement(By locator) {
        logger.info("Scrolling to element: " + locator);
        // Implementation can vary based on platform
    }

    /**
     * Take screenshot (utility method)
     */
    protected void takeScreenshot(String screenshotName) {
        logger.info("Taking screenshot: " + screenshotName);
        // Screenshot logic can be implemented here
    }
}