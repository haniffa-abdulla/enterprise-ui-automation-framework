package com.automation.hooks;

import com.automation.core.config.ConfigManager;
import com.automation.core.context.TestContext;
import com.automation.core.driver.DriverFactory;
import com.automation.core.reporting.ExtentReportManager;
import com.automation.core.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;

/**
 * Application-independent Cucumber lifecycle hooks managing browser setup,
 * failure screenshot attachment, reporting metadata, and thread-safe teardown.
 */
public class CoreHooks {

    private static final Logger LOGGER = LoggerFactory.getLogger(CoreHooks.class);
    private static final String SCENARIO_START_TIME_KEY = "_core.scenarioStartTime";

    private final TestContext testContext;

    public CoreHooks(TestContext testContext) {
        this.testContext = testContext;
    }

    @Before(order = 0)
    public void setUp(Scenario scenario) {
        ConfigManager config = ConfigManager.getInstance();
        testContext.set(SCENARIO_START_TIME_KEY, Instant.now());

        LOGGER.info("=== STARTING SCENARIO: '{}' | tags={} | env={} | browser={} | headless={} | mode={} ===",
                scenario.getName(),
                scenario.getSourceTagNames(),
                config.getActiveEnvironment(),
                config.getBrowser(),
                config.isHeadless(),
                config.getExecutionMode());

        ExtentReportManager.populateSystemInfo(config);

        try {
            if (!DriverFactory.hasDriver()) {
                WebDriver driver = DriverFactory.initDriver(config);
                testContext.setDriver(driver);
            } else {
                testContext.setDriver(DriverFactory.getDriver());
            }
        } catch (Exception e) {
            LOGGER.error("Browser initialization failed for scenario '{}': {}", scenario.getName(), e.getMessage(), e);
            DriverFactory.quitDriver();
            throw e;
        }
    }

    @After(order = 0)
    public void tearDown(Scenario scenario) {
        ConfigManager config = ConfigManager.getInstance();
        Instant startTime = testContext.get(SCENARIO_START_TIME_KEY, Instant.class);
        long durationMs = startTime != null ? Duration.between(startTime, Instant.now()).toMillis() : -1;

        try {
            if (scenario.isFailed() && config.isScreenshotOnFailure() && DriverFactory.hasDriver()) {
                WebDriver driver = testContext.getDriver();
                byte[] screenshotBytes = ScreenshotUtils.captureAsBytes(driver);
                if (screenshotBytes.length > 0) {
                    scenario.attach(screenshotBytes, "image/png", scenario.getName());
                    ScreenshotUtils.saveScreenshot(driver, scenario.getName());
                    LOGGER.info("Attached failure screenshot for scenario '{}'", scenario.getName());
                } else {
                    LOGGER.warn("Screenshot capture returned empty bytes for failed scenario '{}'", scenario.getName());
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed while capturing/attaching screenshot for scenario '{}': {}",
                    scenario.getName(), e.getMessage(), e);
        } finally {
            LOGGER.info("=== FINISHED SCENARIO: '{}' | status={} | duration={} ms ===",
                    scenario.getName(), scenario.getStatus(), durationMs);
            DriverFactory.quitDriver();
            testContext.clear();
        }
    }
}
