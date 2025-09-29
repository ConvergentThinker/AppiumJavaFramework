package com.automation.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import com.automation.config.ConfigManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ExtentReports Manager for test reporting
 */
public class ExtentManager {
    private static final Logger logger = LogManager.getLogger(ExtentManager.class);
    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();
    private static ConfigManager configManager = ConfigManager.getInstance();

    public static ExtentReports createInstance() {
        if (extent == null) {
            String reportPath = getReportPath();
            ExtentSparkReporter htmlReporter = new ExtentSparkReporter(reportPath);
            
            // Configure the HTML reporter
            htmlReporter.config().setTheme(Theme.STANDARD);
            htmlReporter.config().setDocumentTitle("Appium Test Automation Report");
            htmlReporter.config().setReportName("Mobile Test Results");
            
            extent = new ExtentReports();
            extent.attachReporter(htmlReporter);
            
            // Add system information
            extent.setSystemInfo("Platform", configManager.getPlatform());
            extent.setSystemInfo("Test Environment", "Development");
            extent.setSystemInfo("User", System.getProperty("user.name"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
            
            logger.info("ExtentReports initialized with report path: " + reportPath);
        }
        return extent;
    }

    private static String getReportPath() {
        String basePath = configManager.getReportingConfig("extentReportPath");
        if (basePath == null) {
            basePath = "src/test/resources/reports/ExtentReport.html";
        }
        
        // Create timestamped report file
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
        String reportPath = basePath.replace(".html", "_" + timestamp + ".html");
        
        // Ensure directory exists
        File reportFile = new File(reportPath);
        reportFile.getParentFile().mkdirs();
        
        return reportPath;
    }

    public static ExtentTest createTest(String testName) {
        ExtentTest test = extent.createTest(testName);
        extentTest.set(test);
        return test;
    }

    public static ExtentTest getTest() {
        return extentTest.get();
    }

    public static void flush() {
        if (extent != null) {
            extent.flush();
        }
    }

    public static void removeTest() {
        extentTest.remove();
    }
}