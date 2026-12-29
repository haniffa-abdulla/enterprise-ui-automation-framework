package com.automation.core.context;

import com.automation.core.driver.DriverFactory;
import org.openqa.selenium.WebDriver;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Scenario-scoped test context managed by Cucumber PicoContainer dependency injection.
 *
 * <p>Provides controlled access to the current thread's {@link WebDriver} and a scenario-isolated
 * key-value store for sharing dynamic data (such as generated employee IDs or usernames) across steps.
 */
public class TestContext {

    private final Map<String, Object> scenarioData = new HashMap<>();
    private WebDriver driver;

    /**
     * Default constructor required by Cucumber PicoContainer.
     */
    public TestContext() {
    }

    /**
     * Sets the active {@link WebDriver} for the current scenario.
     *
     * @param driver initialized {@link WebDriver}
     */
    public void setDriver(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver, "WebDriver must not be null.");
    }

    /**
     * Returns the active {@link WebDriver} for the current scenario.
     *
     * @return active {@link WebDriver}
     */
    public WebDriver getDriver() {
        return driver != null ? driver : DriverFactory.getDriver();
    }

    /**
     * Stores a value in the scenario context under the given key.
     *
     * @param key   non-blank key
     * @param value value to store
     */
    public void set(String key, Object value) {
        validateKey(key);
        scenarioData.put(key, value);
    }

    /**
     * Retrieves a typed value from the scenario context.
     *
     * @param key  lookup key
     * @param type expected value class
     * @param <T>  target type
     * @return typed value, or {@code null} if key is absent
     * @throws ClassCastException if the stored value cannot be cast to {@code type}
     */
    public <T> T get(String key, Class<T> type) {
        validateKey(key);
        Objects.requireNonNull(type, "Target type must not be null.");
        Object value = scenarioData.get(key);
        if (value == null) {
            return null;
        }
        return type.cast(value);
    }

    /**
     * Retrieves a required value from the scenario context, failing fast if absent.
     *
     * @param key  lookup key
     * @param type expected value class
     * @param <T>  target type
     * @return non-null typed value
     * @throws IllegalStateException if no value is stored for {@code key}
     */
    public <T> T getRequired(String key, Class<T> type) {
        T value = get(key, type);
        if (value == null) {
            throw new IllegalStateException("No scenario context value found for key: '" + key + "'");
        }
        return value;
    }

    /**
     * Convenience helper to retrieve a {@link String} value from the scenario context.
     *
     * @param key lookup key
     * @return string value or {@code null} if absent
     */
    public String getString(String key) {
        return get(key, String.class);
    }

    /**
     * Checks whether the given key exists in the scenario context.
     *
     * @param key lookup key
     * @return {@code true} if present
     */
    public boolean contains(String key) {
        validateKey(key);
        return scenarioData.containsKey(key);
    }

    /**
     * Removes a single entry from the scenario context.
     *
     * @param key key to remove
     */
    public void remove(String key) {
        validateKey(key);
        scenarioData.remove(key);
    }

    /**
     * Clears all stored scenario data.
     */
    public void clear() {
        scenarioData.clear();
    }

    private static void validateKey(String key) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Scenario context key must not be null or blank.");
        }
    }
}
