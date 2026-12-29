package com.automation.core.base;

import com.automation.core.utils.ElementUtils;
import com.automation.core.utils.WaitUtils;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

/**
 * Abstract foundation for all application Page Objects.
 *
 * <p>Uses constructor injection for {@link WebDriver} and initializes {@link WaitUtils}
 * and {@link ElementUtils} without relying on static WebDriver references or page-specific locators.
 */
public abstract class BasePage {

    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final WebDriver driver;
    protected final WaitUtils waitUtils;
    protected final ElementUtils elementUtils;

    /**
     * Constructs a page object bound to the supplied {@link WebDriver}.
     *
     * @param driver active {@link WebDriver} instance
     */
    protected BasePage(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver, "WebDriver must not be null.");
        this.waitUtils = new WaitUtils(driver);
        this.elementUtils = new ElementUtils(driver, this.waitUtils);
    }

    /**
     * Navigates directly to the given URL and waits for page load completion.
     *
     * @param url absolute URL to open
     */
    public void navigateTo(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("Navigation URL must not be null or blank.");
        }
        logger.info("Navigating to URL: {}", url);
        driver.get(url);
        waitUtils.waitForPageLoad();
    }

    /**
     * Refreshes the current browser page and waits for page load completion.
     */
    public void refreshPage() {
        driver.navigate().refresh();
        waitUtils.waitForPageLoad();
    }

    /**
     * Navigates one step back in browser history.
     */
    public void navigateBack() {
        driver.navigate().back();
        waitUtils.waitForPageLoad();
    }

    /**
     * Returns the current browser URL.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * Returns the current document title.
     */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * Verifies whether the current URL contains the expected fragment.
     *
     * @param urlFragment substring expected in the current URL
     * @return {@code true} if the current URL contains {@code urlFragment}
     */
    public boolean isUrlContains(String urlFragment) {
        String currentUrl = getCurrentUrl();
        return currentUrl != null && currentUrl.contains(urlFragment);
    }

    /**
     * Verifies whether the current page title matches the expected value (exact match).
     *
     * @param expectedTitle expected document title
     * @return {@code true} if titles match
     */
    public boolean isTitleEqual(String expectedTitle) {
        return Objects.equals(expectedTitle, getPageTitle());
    }

    /**
     * Waits for the browser document ready state to reach {@code "complete"}.
     */
    public void waitForPageLoad() {
        waitUtils.waitForPageLoad();
    }
}
