package com.automation.core.config;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ConfigManagerTest {

    @Before
    public void setUp() {
        clearTestSystemProperties();
        ConfigManager.reload();
    }

    @After
    public void tearDown() {
        clearTestSystemProperties();
        ConfigManager.reload();
    }

    private void clearTestSystemProperties() {
        System.clearProperty("browser");
        System.clearProperty("headless");
        System.clearProperty("explicit.wait.timeout");
        System.clearProperty("app.base.url");
        System.clearProperty("custom.invalid.int");
        System.clearProperty("custom.invalid.bool");
    }

    @Test
    public void loadsDefaultAndEnvironmentProperties() {
        ConfigManager config = ConfigManager.getInstance();
        assertEquals("orangehrm-demo", config.getActiveEnvironment());
        assertEquals("chrome", config.getBrowser());
        assertFalse(config.isHeadless());
        assertEquals("local", config.getExecutionMode());
        assertEquals("https://opensource-demo.orangehrmlive.com", config.getBaseUrl());
        assertEquals(15, config.getExplicitWaitTimeout());
        assertEquals(30, config.getPageLoadTimeout());
    }

    @Test
    public void systemPropertyOverridesEnvironmentAndDefaultProperties() {
        System.setProperty("browser", "edge");
        System.setProperty("headless", "true");
        System.setProperty("explicit.wait.timeout", "25");
        System.setProperty("app.base.url", "https://override.example.com");

        ConfigManager config = ConfigManager.getInstance();
        assertEquals("edge", config.getBrowser());
        assertTrue(config.isHeadless());
        assertEquals(25, config.getExplicitWaitTimeout());
        assertEquals("https://override.example.com", config.getBaseUrl());
    }

    @Test(expected = IllegalStateException.class)
    public void getRequiredStringThrowsWhenMissing() {
        ConfigManager.getInstance().getRequiredString("non.existent.required.key");
    }

    @Test(expected = IllegalArgumentException.class)
    public void getIntThrowsOnInvalidNumber() {
        System.setProperty("custom.invalid.int", "not-a-number");
        ConfigManager.getInstance().getInt("custom.invalid.int", 10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getBooleanThrowsOnInvalidValue() {
        System.setProperty("custom.invalid.bool", "maybe");
        ConfigManager.getInstance().getBoolean("custom.invalid.bool", false);
    }

    @Test
    public void convertsPropertyKeysToEnvVarNames() {
        assertEquals("APP_BASE_URL", ConfigManager.toEnvVarName("app.base.url"));
        assertEquals("EXPLICIT_WAIT_TIMEOUT", ConfigManager.toEnvVarName("explicit.wait.timeout"));
        assertEquals("BROWSER", ConfigManager.toEnvVarName("browser"));
    }
}
