package com.automation.core.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;

/**
 * Centralized, thread-safe configuration manager supporting layered property resolution.
 *
 * <p>Resolution precedence (highest to lowest):
 * <ol>
 *   <li>JVM system properties ({@code -Dkey=value})</li>
 *   <li>Environment variables ({@code key.name} mapped to {@code KEY_NAME})</li>
 *   <li>Environment-specific properties ({@code config/environments/&lt;env&gt;.properties})</li>
 *   <li>Default framework properties ({@code config/config.properties})</li>
 * </ol>
 */
public final class ConfigManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConfigManager.class);

    private static final String DEFAULT_CONFIG_PATH = "config/config.properties";
    private static final String ENV_CONFIG_PATTERN = "config/environments/%s.properties";

    private static volatile ConfigManager instance;

    private final Properties defaultProperties;
    private final Properties environmentProperties;
    private final String activeEnvironment;

    private ConfigManager() {
        this.defaultProperties = loadProperties(DEFAULT_CONFIG_PATH, true);
        this.activeEnvironment = resolveEnvironment();
        String envPath = String.format(ENV_CONFIG_PATTERN, activeEnvironment);
        this.environmentProperties = loadProperties(envPath, false);
        LOGGER.info("ConfigManager initialized for environment '{}'", activeEnvironment);
    }

    /**
     * Returns the singleton {@link ConfigManager} instance.
     *
     * @return the shared {@link ConfigManager}
     */
    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }

    /**
     * Reloads configuration from disk and system properties. Useful in unit tests.
     */
    public static void reload() {
        synchronized (ConfigManager.class) {
            instance = new ConfigManager();
        }
    }

    private String resolveEnvironment() {
        String sysEnv = System.getProperty("env");
        if (isNonBlank(sysEnv)) {
            return sysEnv.trim();
        }
        String osEnv = System.getenv("ENV");
        if (isNonBlank(osEnv)) {
            return osEnv.trim();
        }
        String propEnv = defaultProperties.getProperty("env");
        if (isNonBlank(propEnv)) {
            return propEnv.trim();
        }
        throw new IllegalStateException("Required property 'env' is not configured.");
    }

    private Properties loadProperties(String resourcePath, boolean required) {
        Properties props = new Properties();
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream inputStream = classLoader.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                if (required) {
                    throw new IllegalStateException("Required configuration file not found on classpath: " + resourcePath);
                }
                LOGGER.warn("Optional configuration file not found on classpath: {}", resourcePath);
                return props;
            }
            props.load(inputStream);
            LOGGER.debug("Loaded configuration resource: {}", resourcePath);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load configuration resource: " + resourcePath, e);
        }
        return props;
    }

    /**
     * Retrieves a string property using the configured precedence order.
     *
     * @param key the property key
     * @return trimmed property value, or {@code null} if not found or blank
     */
    public String getString(String key) {
        if (!isNonBlank(key)) {
            throw new IllegalArgumentException("Configuration key must not be null or blank.");
        }

        String sysValue = System.getProperty(key);
        if (isNonBlank(sysValue)) {
            return sysValue.trim();
        }

        String envValue = System.getenv(toEnvVarName(key));
        if (isNonBlank(envValue)) {
            return envValue.trim();
        }

        String envPropValue = environmentProperties.getProperty(key);
        if (isNonBlank(envPropValue)) {
            return envPropValue.trim();
        }

        String defaultPropValue = defaultProperties.getProperty(key);
        if (isNonBlank(defaultPropValue)) {
            return defaultPropValue.trim();
        }

        return null;
    }

    /**
     * Retrieves a string property or returns a fallback value if absent.
     *
     * @param key          the property key
     * @param defaultValue fallback value if key is missing or blank
     * @return resolved value or {@code defaultValue}
     */
    public String getString(String key, String defaultValue) {
        String value = getString(key);
        return value != null ? value : defaultValue;
    }

    /**
     * Retrieves a required string property and fails fast if missing or blank.
     *
     * @param key the required property key
     * @return non-blank resolved value
     * @throws IllegalStateException if the property is not defined
     */
    public String getRequiredString(String key) {
        String value = getString(key);
        if (value == null) {
            throw new IllegalStateException(
                    "Missing required configuration property '" + key + "' (also checked env var '" + toEnvVarName(key) + "').");
        }
        return value;
    }

    /**
     * Retrieves an integer property or returns the default value if absent.
     *
     * @param key          the property key
     * @param defaultValue fallback integer value
     * @return parsed integer value
     * @throws IllegalArgumentException if the configured value is not a valid integer
     */
    public int getInt(String key, int defaultValue) {
        String value = getString(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Configuration property '" + key + "' must be a valid integer, but was: '" + value + "'", e);
        }
    }

    /**
     * Retrieves a boolean property or returns the default value if absent.
     *
     * @param key          the property key
     * @param defaultValue fallback boolean value
     * @return parsed boolean value
     */
    public boolean getBoolean(String key, boolean defaultValue) {
        String value = getString(key);
        if (value == null) {
            return defaultValue;
        }
        if ("true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value)) {
            return Boolean.parseBoolean(value);
        }
        throw new IllegalArgumentException(
                "Configuration property '" + key + "' must be 'true' or 'false', but was: '" + value + "'");
    }

    /**
     * Converts a dotted property key into an uppercase underscore environment variable name.
     *
     * @param key property key (e.g., {@code app.base.url})
     * @return environment variable name (e.g., {@code APP_BASE_URL})
     */
    static String toEnvVarName(String key) {
        return key.trim()
                .replace('.', '_')
                .replace('-', '_')
                .toUpperCase(Locale.ROOT);
    }

    private static boolean isNonBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    // ---- Typed Framework Accessors ----

    public String getActiveEnvironment() {
        return activeEnvironment;
    }

    public String getBrowser() {
        return getString("browser", "chrome").toLowerCase(Locale.ROOT);
    }

    public boolean isHeadless() {
        return getBoolean("headless", false);
    }

    public String getExecutionMode() {
        return getString("execution.mode", "local").toLowerCase(Locale.ROOT);
    }

    public String getGridUrl() {
        return getRequiredString("grid.url");
    }

    public String getBaseUrl() {
        return getRequiredString("app.base.url");
    }

    public int getExplicitWaitTimeout() {
        return getInt("explicit.wait.timeout", 15);
    }

    public int getPageLoadTimeout() {
        return getInt("page.load.timeout", 30);
    }

    public int getScriptTimeout() {
        return getInt("script.timeout", 30);
    }

    public boolean isWindowMaximize() {
        return getBoolean("window.maximize", true);
    }

    public int getWindowWidth() {
        return getInt("window.width", 1920);
    }

    public int getWindowHeight() {
        return getInt("window.height", 1080);
    }

    public boolean isScreenshotOnFailure() {
        return getBoolean("screenshot.on.failure", true);
    }

    public String getScreenshotDir() {
        return getString("screenshot.dir", "target/screenshots");
    }

    public String getTestEmailDomain() {
        return getString("test.email.domain", "example.com");
    }
}
