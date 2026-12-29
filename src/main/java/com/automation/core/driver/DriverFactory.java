package com.automation.core.driver;

import com.automation.core.config.ConfigManager;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Manages thread-isolated {@link WebDriver} lifecycles using {@link ThreadLocal}.
 */
public final class DriverFactory {

    private static final Logger LOGGER = LoggerFactory.getLogger(DriverFactory.class);

    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    private DriverFactory() {
    }

    /**
     * Initializes a new {@link WebDriver} for the current thread using the default {@link ConfigManager}.
     *
     * @return initialized {@link WebDriver}
     */
    public static WebDriver initDriver() {
        return initDriver(ConfigManager.getInstance());
    }

    /**
     * Initializes a new {@link WebDriver} for the current thread using the given {@link ConfigManager}.
     *
     * @param config configuration manager supplying browser, timeout, and window settings
     * @return initialized {@link WebDriver}
     */
    public static WebDriver initDriver(ConfigManager config) {
        if (hasDriver()) {
            LOGGER.warn("Existing WebDriver detected on thread '{}'; quitting before reinitializing.",
                    Thread.currentThread().getName());
            quitDriver();
        }

        BrowserManager browserManager = new BrowserManager();
        WebDriver driver = browserManager.createDriver(config);

        configureDriver(driver, config);
        DRIVER_THREAD_LOCAL.set(driver);
        return driver;
    }

    private static void configureDriver(WebDriver driver, ConfigManager config) {
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(config.getPageLoadTimeout()));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(config.getScriptTimeout()));
        driver.manage().deleteAllCookies();

        if (!config.isHeadless()) {
            if (config.isWindowMaximize()) {
                driver.manage().window().maximize();
            } else {
                driver.manage().window().setSize(new Dimension(config.getWindowWidth(), config.getWindowHeight()));
            }
        }
    }

    /**
     * Returns the active {@link WebDriver} bound to the current thread.
     *
     * @return active {@link WebDriver}
     * @throws IllegalStateException if no driver has been initialized for the current thread
     */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver is not initialized for thread '" + Thread.currentThread().getName()
                            + "'. Call DriverFactory.initDriver() before accessing the driver.");
        }
        return driver;
    }

    /**
     * Checks whether a {@link WebDriver} instance is currently bound to this thread.
     *
     * @return {@code true} if a driver exists for the current thread
     */
    public static boolean hasDriver() {
        return DRIVER_THREAD_LOCAL.get() != null;
    }

    /**
     * Safely quits the current thread's {@link WebDriver} and clears the {@link ThreadLocal} reference.
     */
    public static void quitDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver == null) {
            return;
        }
        try {
            LOGGER.info("Quitting WebDriver for thread '{}'", Thread.currentThread().getName());
            driver.quit();
        } catch (Exception e) {
            LOGGER.error("Error occurred while quitting WebDriver: {}", e.getMessage(), e);
        } finally {
            DRIVER_THREAD_LOCAL.remove();
        }
    }
}
