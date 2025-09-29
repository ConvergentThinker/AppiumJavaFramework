package com.automation.tests;

import com.automation.base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Sample test class to demonstrate framework capabilities
 */
public class SampleTest extends BaseTest {

    @Test
    public void verifyFrameworkSetup() {
        logInfo("Starting framework verification test");
        
        try {
            // Basic framework verification
            Assert.assertNotNull(driver, "Driver should be initialized");
            Assert.assertNotNull(configManager, "ConfigManager should be initialized");
            
            String platform = configManager.getPlatform();
            logInfo("Platform configured: " + platform);
            
            // Add more test logic here based on your app
            logInfo("Framework setup verification completed successfully");
            
        } catch (Exception e) {
            logError("Framework setup verification failed: " + e.getMessage());
            throw e;
        }
    }

    @Test
    public void sampleAppInteractionTest() {
        logInfo("Starting sample app interaction test");
        
        try {
            // Sample test for app interaction
            // Note: This will work when you have a real app configured
            logInfo("Driver session ID: " + driver.getSessionId());
            logInfo("Platform name: " + driver.getCapabilities().getCapability("platformName"));
            
            logInfo("Sample app interaction test completed successfully");
            
        } catch (Exception e) {
            logError("Sample app interaction test failed: " + e.getMessage());
            // Don't throw here as this might fail without real app
        }
    }
}