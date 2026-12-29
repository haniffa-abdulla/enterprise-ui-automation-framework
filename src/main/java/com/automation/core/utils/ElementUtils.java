package com.automation.core.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Objects;

/**
 * Reusable, resilient Selenium element interaction utilities with explicit waits,
 * stale-element retry handling, and descriptive error reporting.
 */
public class ElementUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger(ElementUtils.class);
    private static final int MAX_STALE_RETRIES = 2;

    private final WebDriver driver;
    private final WaitUtils waitUtils;

    public ElementUtils(WebDriver driver, WaitUtils waitUtils) {
        this.driver = Objects.requireNonNull(driver, "WebDriver must not be null.");
        this.waitUtils = Objects.requireNonNull(waitUtils, "WaitUtils must not be null.");
    }

    /**
     * Waits for an element to be clickable and clicks it, retrying on transient stale references.
     */
    public void click(By locator) {
        int attempts = 0;
        while (true) {
            try {
                WebElement element = waitUtils.waitForClickability(locator);
                element.click();
                LOGGER.debug("Clicked element: {}", locator);
                return;
            } catch (StaleElementReferenceException e) {
                attempts++;
                if (attempts > MAX_STALE_RETRIES) {
                    throw new WebDriverException("Failed to click element after stale-element retries: " + locator, e);
                }
                LOGGER.debug("Stale element on click {} (attempt {}/{})", locator, attempts, MAX_STALE_RETRIES);
            } catch (WebDriverException e) {
                throw new WebDriverException("Failed to click element: " + locator, e);
            }
        }
    }

    public void click(WebElement element) {
        try {
            waitUtils.waitForClickability(element).click();
        } catch (WebDriverException e) {
            throw new WebDriverException("Failed to click WebElement: " + element, e);
        }
    }

    /**
     * Waits for an input element to be visible, clears existing content, and enters text.
     */
    public void type(By locator, String text) {
        Objects.requireNonNull(text, "Text to type must not be null for locator: " + locator);
        int attempts = 0;
        while (true) {
            try {
                WebElement element = waitUtils.waitForVisibility(locator);
                clearElement(element);
                element.sendKeys(text);
                LOGGER.debug("Typed text into element: {}", locator);
                return;
            } catch (StaleElementReferenceException e) {
                attempts++;
                if (attempts > MAX_STALE_RETRIES) {
                    throw new WebDriverException("Failed to type into element after stale-element retries: " + locator, e);
                }
                LOGGER.debug("Stale element on type {} (attempt {}/{})", locator, attempts, MAX_STALE_RETRIES);
            } catch (WebDriverException e) {
                throw new WebDriverException("Failed to type into element: " + locator, e);
            }
        }
    }

    public void type(WebElement element, String text) {
        Objects.requireNonNull(text, "Text to type must not be null.");
        try {
            WebElement visible = waitUtils.waitForVisibility(element);
            clearElement(visible);
            visible.sendKeys(text);
        } catch (WebDriverException e) {
            throw new WebDriverException("Failed to type into WebElement: " + element, e);
        }
    }

    /**
     * Clears an input element, falling back to select-all + backspace for reactive/controlled inputs.
     */
    public void clear(By locator) {
        WebElement element = waitUtils.waitForVisibility(locator);
        clearElement(element);
    }

    public void clear(WebElement element) {
        clearElement(waitUtils.waitForVisibility(element));
    }

    private void clearElement(WebElement element) {
        element.clear();
        String remaining = element.getAttribute("value");
        if (remaining != null && !remaining.isEmpty()) {
            element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        }
    }

    /**
     * Waits for an element to be visible and returns its trimmed text.
     */
    public String getText(By locator) {
        int attempts = 0;
        while (true) {
            try {
                String text = waitUtils.waitForVisibility(locator).getText();
                return text != null ? text.trim() : "";
            } catch (StaleElementReferenceException e) {
                attempts++;
                if (attempts > MAX_STALE_RETRIES) {
                    throw new WebDriverException("Failed to read text after stale-element retries: " + locator, e);
                }
            }
        }
    }

    public String getText(WebElement element) {
        String text = waitUtils.waitForVisibility(element).getText();
        return text != null ? text.trim() : "";
    }

    /**
     * Returns whether an element located by {@code locator} is currently displayed without throwing
     * on absence or staleness.
     */
    public boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            LOGGER.debug("Element not displayed: {}", locator);
            return false;
        }
    }

    /**
     * Waits up to {@code timeout} for an element to become visible and returns {@code true} if displayed.
     */
    public boolean isDisplayed(By locator, Duration timeout) {
        try {
            return waitUtils.waitForVisibility(locator, timeout).isDisplayed();
        } catch (TimeoutException | NoSuchElementException | StaleElementReferenceException e) {
            LOGGER.debug("Element {} not displayed within {}s", locator, timeout.toSeconds());
            return false;
        }
    }

    public boolean isDisplayed(WebElement element) {
        try {
            return element != null && element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            LOGGER.debug("WebElement not displayed");
            return false;
        }
    }

    /**
     * Returns whether an element located by {@code locator} is currently enabled.
     */
    public boolean isEnabled(By locator) {
        try {
            return waitUtils.waitForPresence(locator).isEnabled();
        } catch (TimeoutException | NoSuchElementException | StaleElementReferenceException e) {
            LOGGER.debug("Element not enabled: {}", locator);
            return false;
        }
    }

    public boolean isEnabled(WebElement element) {
        try {
            return element != null && element.isEnabled();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    /**
     * Selects an option by visible text from a standard HTML {@code <select>} dropdown.
     */
    public void selectDropdown(By locator, String visibleText) {
        WebElement selectElement = waitUtils.waitForVisibility(locator);
        new Select(selectElement).selectByVisibleText(visibleText);
        LOGGER.debug("Selected '{}' from dropdown {}", visibleText, locator);
    }

    /**
     * Selects an option by {@code value} attribute from a standard HTML {@code <select>} dropdown.
     */
    public void selectDropdownByValue(By locator, String value) {
        WebElement selectElement = waitUtils.waitForVisibility(locator);
        new Select(selectElement).selectByValue(value);
        LOGGER.debug("Selected value '{}' from dropdown {}", value, locator);
    }

    /**
     * Selects an option from a non-native custom dropdown component by clicking the trigger
     * and then clicking the resolved option locator.
     *
     * @param triggerLocator locator for the dropdown trigger
     * @param optionLocator  locator for the target option element once expanded
     */
    public void selectCustomDropdown(By triggerLocator, By optionLocator) {
        click(triggerLocator);
        click(optionLocator);
        LOGGER.debug("Selected custom dropdown option {} via trigger {}", optionLocator, triggerLocator);
    }

    /**
     * Scrolls the target element into the center of the viewport.
     */
    public void scrollIntoView(By locator) {
        WebElement element = waitUtils.waitForPresence(locator);
        scrollIntoView(element);
    }

    public void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({behavior: 'instant', block: 'center'});", element);
    }

    /**
     * Moves the mouse pointer over the target element.
     */
    public void hover(By locator) {
        WebElement element = waitUtils.waitForVisibility(locator);
        hover(element);
    }

    public void hover(WebElement element) {
        new Actions(driver).moveToElement(element).perform();
    }

    /**
     * Performs a JavaScript click fallback for elements intercepted by overlays or custom styling.
     * Prefer {@link #click(By)} whenever native Selenium clicking succeeds.
     */
    public void jsClick(By locator) {
        WebElement element = waitUtils.waitForPresence(locator);
        jsClick(element);
    }

    public void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        LOGGER.debug("Performed JS click on element");
    }

    /**
     * Retrieves the specified DOM attribute from the element located by {@code locator}.
     */
    public String getAttribute(By locator, String attributeName) {
        return waitUtils.waitForPresence(locator).getAttribute(attributeName);
    }

    public String getAttribute(WebElement element, String attributeName) {
        return waitUtils.waitForVisibility(element).getAttribute(attributeName);
    }
}
