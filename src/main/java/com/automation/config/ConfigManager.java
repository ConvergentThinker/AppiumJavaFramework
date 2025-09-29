package com.automation.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration Manager for loading and managing test configurations
 */
public class ConfigManager {
    private static final Logger logger = LogManager.getLogger(ConfigManager.class);
    private static ConfigManager instance;
    private JsonNode config;
    private Properties systemProps;

    private ConfigManager() {
        loadConfiguration();
        loadSystemProperties();
    }

    public static synchronized ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }

    private void loadConfiguration() {
        try (InputStream inputStream = getClass().getClassLoader()
                .getResourceAsStream("config/config.json")) {
            if (inputStream == null) {
                throw new RuntimeException("Configuration file not found: config/config.json");
            }
            ObjectMapper mapper = new ObjectMapper();
            config = mapper.readTree(inputStream);
            logger.info("Configuration loaded successfully");
        } catch (IOException e) {
            logger.error("Failed to load configuration: " + e.getMessage(), e);
            throw new RuntimeException("Failed to load configuration", e);
        }
    }

    private void loadSystemProperties() {
        systemProps = System.getProperties();
    }

    public String getPlatform() {
        return System.getProperty("platform", "android").toLowerCase();
    }

    public JsonNode getPlatformConfig() {
        String platform = getPlatform();
        return config.get(platform);
    }

    public String getCapability(String key) {
        JsonNode platformConfig = getPlatformConfig();
        return platformConfig != null && platformConfig.has(key) 
            ? platformConfig.get(key).asText() : null;
    }

    public int getCapabilityAsInt(String key, int defaultValue) {
        JsonNode platformConfig = getPlatformConfig();
        return platformConfig != null && platformConfig.has(key) 
            ? platformConfig.get(key).asInt() : defaultValue;
    }

    public boolean getCapabilityAsBoolean(String key, boolean defaultValue) {
        JsonNode platformConfig = getPlatformConfig();
        return platformConfig != null && platformConfig.has(key) 
            ? platformConfig.get(key).asBoolean() : defaultValue;
    }

    public String getReportingConfig(String key) {
        JsonNode reportingConfig = config.get("reporting");
        return reportingConfig != null && reportingConfig.has(key) 
            ? reportingConfig.get(key).asText() : null;
    }

    public String getLoggingConfig(String key) {
        JsonNode loggingConfig = config.get("logging");
        return loggingConfig != null && loggingConfig.has(key) 
            ? loggingConfig.get(key).asText() : null;
    }

    public String getSystemProperty(String key, String defaultValue) {
        return systemProps.getProperty(key, defaultValue);
    }
}