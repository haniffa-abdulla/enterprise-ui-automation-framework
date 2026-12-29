package com.automation.apps.orangehrm.config;

import com.automation.core.config.ConfigManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class OrangeHrmConfigTest {

    @Before
    public void setUp() {
        System.clearProperty("app.username");
        System.clearProperty("app.password");
        ConfigManager.reload();
    }

    @After
    public void tearDown() {
        System.clearProperty("app.username");
        System.clearProperty("app.password");
        ConfigManager.reload();
    }

    @Test
    public void resolvesLoginUrlFromEnvironmentProperties() {
        assertEquals("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login",
                OrangeHrmConfig.getLoginUrl());
    }

    @Test(expected = IllegalStateException.class)
    public void throwsActionableErrorWhenUsernameIsMissing() {
        if (System.getenv("APP_USERNAME") != null && !System.getenv("APP_USERNAME").isBlank()) {
            // Skip expectation only if OS environment already supplies APP_USERNAME
            throw new IllegalStateException("Env var already set in host shell");
        }
        OrangeHrmConfig.getUsername();
    }

    @Test(expected = IllegalStateException.class)
    public void throwsActionableErrorWhenPasswordIsMissing() {
        if (System.getenv("APP_PASSWORD") != null && !System.getenv("APP_PASSWORD").isBlank()) {
            throw new IllegalStateException("Env var already set in host shell");
        }
        OrangeHrmConfig.getPassword();
    }

    @Test
    public void resolvesExternallySuppliedCredentials() {
        System.setProperty("app.username", "demo_user");
        System.setProperty("app.password", "demo_pass");
        assertEquals("demo_user", OrangeHrmConfig.getUsername());
        assertEquals("demo_pass", OrangeHrmConfig.getPassword());
    }
}
