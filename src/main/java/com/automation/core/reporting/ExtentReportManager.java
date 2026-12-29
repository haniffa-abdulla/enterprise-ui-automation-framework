package com.automation.core.reporting;

import com.automation.core.config.ConfigManager;
import com.automation.core.utils.ScreenshotUtils;
import com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter;
import com.aventstack.extentreports.service.ExtentService;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Base64;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Lightweight integration helper for the ExtentReports Cucumber 7 adapter.
 *
 * <p>Relies on the adapter's managed {@link ExtentService} instance to avoid creating duplicate
 * report engines, while populating clean runtime metadata and providing screenshot logging helpers.
 */
public final class ExtentReportManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExtentReportManager.class);
    private static final AtomicBoolean SYSTEM_INFO_INITIALIZED = new AtomicBoolean(false);

    private ExtentReportManager() {
    }

    /**
     * Populates runtime execution metadata once per test run on the Extent report instance.
     *
     * @param config active {@link ConfigManager}
     */
    public static void populateSystemInfo(ConfigManager config) {
        if (!SYSTEM_INFO_INITIALIZED.compareAndSet(false, true)) {
            return;
        }
        try {
            ExtentService.getInstance().setSystemInfo("Environment", config.getActiveEnvironment());
            ExtentService.getInstance().setSystemInfo("Browser", config.getBrowser());
            ExtentService.getInstance().setSystemInfo("Headless", String.valueOf(config.isHeadless()));
            ExtentService.getInstance().setSystemInfo("Execution Mode", config.getExecutionMode());
            ExtentService.getInstance().setSystemInfo("OS", System.getProperty("os.name"));
            ExtentService.getInstance().setSystemInfo("Java Version", System.getProperty("java.version"));
            LOGGER.debug("Populated ExtentReports runtime system information.");
        } catch (Exception e) {
            LOGGER.warn("Unable to populate ExtentReports system info (adapter may not be active): {}", e.getMessage());
        }
    }

    /**
     * Appends an informational step log message to the active Cucumber Extent test node.
     *
     * @param message message to record
     */
    public static void logInfo(String message) {
        if (message == null) {
            return;
        }
        try {
            ExtentCucumberAdapter.addTestStepLog(message);
        } catch (Exception e) {
            LOGGER.debug("ExtentCucumberAdapter step log skipped (no active Cucumber step): {}", e.getMessage());
        }
    }

    /**
     * Captures a screenshot and returns its Base64-encoded PNG representation for report embedding.
     *
     * @param driver active {@link WebDriver}
     * @return Base64-encoded PNG string, or empty string if capture failed
     */
    public static String captureBase64Screenshot(WebDriver driver) {
        byte[] bytes = ScreenshotUtils.captureAsBytes(driver);
        if (bytes.length == 0) {
            return "";
        }
        return Base64.getEncoder().encodeToString(bytes);
    }
}
