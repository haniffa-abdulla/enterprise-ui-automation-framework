package com.automation.core.driver;

import com.automation.core.config.ConfigManager;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Objects;

/**
 * Responsible for building browser-specific {@link Capabilities} and instantiating
 * local or Selenium Grid {@link WebDriver} sessions.
 */
public class BrowserManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(BrowserManager.class);

    private static final String MODE_LOCAL = "local";
    private static final String MODE_GRID = "grid";

    /**
     * Creates a new {@link WebDriver} instance based on the provided {@link ConfigManager}.
     *
     * @param config active configuration manager
     * @return newly created {@link WebDriver}
     */
    public WebDriver createDriver(ConfigManager config) {
        Objects.requireNonNull(config, "ConfigManager must not be null.");

        String browser = config.getBrowser();
        String mode = config.getExecutionMode();
        boolean headless = config.isHeadless();
        int width = config.getWindowWidth();
        int height = config.getWindowHeight();

        LOGGER.info("Initializing WebDriver [browser={}, mode={}, headless={}, window={}x{}]",
                browser, mode, headless, width, height);

        if (MODE_GRID.equals(mode)) {
            return createRemoteDriver(browser, headless, width, height, config.getGridUrl());
        }
        if (MODE_LOCAL.equals(mode)) {
            return createLocalDriver(browser, headless, width, height);
        }

        throw new IllegalArgumentException(
                "Unsupported execution.mode '" + mode + "'. Supported values: local, grid.");
    }

    private WebDriver createLocalDriver(String browser, boolean headless, int width, int height) {
        switch (browser) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                return new ChromeDriver(buildChromeOptions(headless, width, height));
            case "edge":
                WebDriverManager.edgedriver().setup();
                return new EdgeDriver(buildEdgeOptions(headless, width, height));
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                return new FirefoxDriver(buildFirefoxOptions(headless, width, height));
            default:
                throw new IllegalArgumentException(
                        "Unsupported browser '" + browser + "'. Supported browsers: chrome, edge, firefox.");
        }
    }

    private WebDriver createRemoteDriver(String browser, boolean headless, int width, int height, String gridUrl) {
        Capabilities capabilities = buildCapabilities(browser, headless, width, height);
        URL remoteUrl = parseGridUrl(gridUrl);
        LOGGER.info("Connecting to Selenium Grid at {}", remoteUrl);
        return new RemoteWebDriver(remoteUrl, capabilities);
    }

    private Capabilities buildCapabilities(String browser, boolean headless, int width, int height) {
        switch (browser) {
            case "chrome":
                return buildChromeOptions(headless, width, height);
            case "edge":
                return buildEdgeOptions(headless, width, height);
            case "firefox":
                return buildFirefoxOptions(headless, width, height);
            default:
                throw new IllegalArgumentException(
                        "Unsupported browser '" + browser + "'. Supported browsers: chrome, edge, firefox.");
        }
    }

    ChromeOptions buildChromeOptions(boolean headless, int width, int height) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=" + width + "," + height);
        }
        return options;
    }

    EdgeOptions buildEdgeOptions(boolean headless, int width, int height) {
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--disable-notifications");
        options.addArguments("--remote-allow-origins=*");
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=" + width + "," + height);
        }
        return options;
    }

    FirefoxOptions buildFirefoxOptions(boolean headless, int width, int height) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
            options.addArguments("--width=" + width);
            options.addArguments("--height=" + height);
        }
        return options;
    }

    private URL parseGridUrl(String gridUrl) {
        try {
            return URI.create(gridUrl).toURL();
        } catch (IllegalArgumentException | MalformedURLException e) {
            throw new IllegalArgumentException("Invalid Selenium Grid URL configured: '" + gridUrl + "'", e);
        }
    }
}
