package com.automation.core.utils;

import com.automation.core.config.ConfigManager;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Explicit and fluent synchronization utilities built on Selenium {@link WebDriverWait}
 * and {@link FluentWait}. Eliminates hard {@code Thread.sleep} calls across the framework.
 */
public class WaitUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger(WaitUtils.class);
    private static final Duration DEFAULT_POLLING = Duration.ofMillis(250);

    private final WebDriver driver;
    private final Duration defaultTimeout;

    /**
     * Creates a {@link WaitUtils} instance using the configured default explicit wait timeout.
     *
     * @param driver active {@link WebDriver}
     */
    public WaitUtils(WebDriver driver) {
        this(driver, Duration.ofSeconds(ConfigManager.getInstance().getExplicitWaitTimeout()));
    }

    /**
     * Creates a {@link WaitUtils} instance with a custom default timeout.
     *
     * @param driver         active {@link WebDriver}
     * @param defaultTimeout default explicit wait duration
     */
    public WaitUtils(WebDriver driver, Duration defaultTimeout) {
        this.driver = Objects.requireNonNull(driver, "WebDriver must not be null.");
        this.defaultTimeout = Objects.requireNonNull(defaultTimeout, "Default timeout must not be null.");
    }

    private WebDriverWait createWait(Duration timeout) {
        return new WebDriverWait(driver, timeout);
    }

    /**
     * Waits until the element located by {@code locator} is visible on the page.
     */
    public WebElement waitForVisibility(By locator) {
        return waitForVisibility(locator, defaultTimeout);
    }

    public WebElement waitForVisibility(By locator, Duration timeout) {
        return createWait(timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForVisibility(WebElement element) {
        return createWait(defaultTimeout).until(ExpectedConditions.visibilityOf(element));
    }

    /**
     * Waits until all elements located by {@code locator} are visible.
     */
    public List<WebElement> waitForAllVisible(By locator) {
        return createWait(defaultTimeout).until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    /**
     * Waits until the element located by {@code locator} is either invisible or absent from the DOM.
     */
    public boolean waitForInvisibility(By locator) {
        return waitForInvisibility(locator, defaultTimeout);
    }

    public boolean waitForInvisibility(By locator, Duration timeout) {
        return createWait(timeout).until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public boolean waitForInvisibility(WebElement element) {
        return createWait(defaultTimeout).until(ExpectedConditions.invisibilityOf(element));
    }

    /**
     * Waits until the element located by {@code locator} is visible and enabled for clicking.
     */
    public WebElement waitForClickability(By locator) {
        return waitForClickability(locator, defaultTimeout);
    }

    public WebElement waitForClickability(By locator, Duration timeout) {
        return createWait(timeout).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForClickability(WebElement element) {
        return createWait(defaultTimeout).until(ExpectedConditions.elementToBeClickable(element));
    }

    /**
     * Waits until the element located by {@code locator} is present in the DOM.
     */
    public WebElement waitForPresence(By locator) {
        return waitForPresence(locator, defaultTimeout);
    }

    public WebElement waitForPresence(By locator, Duration timeout) {
        return createWait(timeout).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /**
     * Waits until the current browser URL contains the specified fragment.
     */
    public boolean waitForUrlContains(String urlFragment) {
        return createWait(defaultTimeout).until(ExpectedConditions.urlContains(urlFragment));
    }

    /**
     * Waits until the current browser URL equals the expected URL.
     */
    public boolean waitForUrlToBe(String expectedUrl) {
        return createWait(defaultTimeout).until(ExpectedConditions.urlToBe(expectedUrl));
    }

    /**
     * Waits until the current browser URL changes away from {@code previousUrl}.
     */
    public boolean waitForUrlChange(String previousUrl) {
        return createWait(defaultTimeout).until(ExpectedConditions.not(ExpectedConditions.urlToBe(previousUrl)));
    }

    /**
     * Waits until the specified text is present inside the element located by {@code locator}.
     */
    public boolean waitForTextPresent(By locator, String expectedText) {
        return createWait(defaultTimeout).until(ExpectedConditions.textToBePresentInElementLocated(locator, expectedText));
    }

    /**
     * Waits until the element located by {@code locator} contains non-empty text.
     */
    public boolean waitForNonEmptyText(By locator) {
        return createWait(defaultTimeout).until(d -> {
            try {
                String text = d.findElement(locator).getText();
                return text != null && !text.trim().isEmpty();
            } catch (NoSuchElementException | StaleElementReferenceException e) {
                return false;
            }
        });
    }

    /**
     * Waits for a JavaScript alert dialog and returns it.
     */
    public Alert waitForAlert() {
        return createWait(defaultTimeout).until(ExpectedConditions.alertIsPresent());
    }

    /**
     * Checks whether a JavaScript alert appears within the given timeout.
     */
    public boolean isAlertPresent(Duration timeout) {
        try {
            createWait(timeout).until(ExpectedConditions.alertIsPresent());
            return true;
        } catch (TimeoutException e) {
            LOGGER.debug("No alert present within {} ms", timeout.toMillis());
            return false;
        }
    }

    /**
     * Waits until {@code document.readyState} reaches {@code "complete"}.
     */
    public void waitForPageLoad() {
        createWait(defaultTimeout).until((ExpectedCondition<Boolean>) d -> {
            if (!(d instanceof JavascriptExecutor)) {
                return true;
            }
            Object state = ((JavascriptExecutor) d).executeScript("return document.readyState");
            return "complete".equals(state);
        });
    }

    /**
     * Waits for a loading indicator or spinner to disappear.
     * Succeeds immediately if no loader is currently visible.
     *
     * @param loaderLocator locator for the spinner or overlay element
     */
    public void waitForLoaderToDisappear(By loaderLocator) {
        waitForLoaderToDisappear(loaderLocator, defaultTimeout);
    }

    public void waitForLoaderToDisappear(By loaderLocator, Duration timeout) {
        try {
            if (driver.findElements(loaderLocator).isEmpty()) {
                return;
            }
            createWait(timeout).until(ExpectedConditions.invisibilityOfElementLocated(loaderLocator));
        } catch (TimeoutException e) {
            LOGGER.warn("Loader {} remained visible after {} seconds", loaderLocator, timeout.toSeconds());
            throw e;
        }
    }

    /**
     * Executes a custom {@link ExpectedCondition} with the default timeout.
     */
    public <T> T until(ExpectedCondition<T> condition) {
        return createWait(defaultTimeout).until(condition);
    }

    /**
     * Executes a {@link FluentWait} ignoring transient {@link NoSuchElementException}
     * and {@link StaleElementReferenceException} errors.
     */
    public <T> T fluentWait(Function<WebDriver, T> condition, Duration timeout, Duration pollingInterval) {
        FluentWait<WebDriver> wait = new FluentWait<>(driver)
                .withTimeout(timeout)
                .pollingEvery(pollingInterval != null ? pollingInterval : DEFAULT_POLLING)
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
        return wait.until(condition);
    }
}
