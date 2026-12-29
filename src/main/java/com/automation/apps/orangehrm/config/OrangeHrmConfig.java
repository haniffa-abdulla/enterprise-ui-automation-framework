package com.automation.apps.orangehrm.config;

import com.automation.core.config.ConfigManager;

/**
 * Application-specific configuration accessor for OrangeHRM Demo.
 *
 * <p>Delegates to {@link ConfigManager} so the generic framework core remains
 * completely decoupled from OrangeHRM. Credentials are always resolved externally
 * (JVM {@code -Dapp.username}/{@code -Dapp.password} or {@code APP_USERNAME}/{@code APP_PASSWORD})
 * and are never logged.
 */
public final class OrangeHrmConfig {

    private static final String LOGIN_PATH = "/web/index.php/auth/login";

    private OrangeHrmConfig() {
    }

    public static String getBaseUrl() {
        String baseUrl = ConfigManager.getInstance().getBaseUrl();
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    public static String getLoginUrl() {
        return getBaseUrl() + LOGIN_PATH;
    }

    /**
     * Resolves the externally configured OrangeHRM username.
     *
     * @return non-blank username
     * @throws IllegalStateException if no username was supplied externally
     */
    public static String getUsername() {
        String username = ConfigManager.getInstance().getString("app.username");
        if (username == null) {
            throw new IllegalStateException(
                    "OrangeHRM username is not configured. Supply credentials externally via "
                            + "-Dapp.username=<username> or the APP_USERNAME environment variable.");
        }
        return username;
    }

    /**
     * Resolves the externally configured OrangeHRM password without logging its value.
     *
     * @return non-blank password
     * @throws IllegalStateException if no password was supplied externally
     */
    public static String getPassword() {
        String password = ConfigManager.getInstance().getString("app.password");
        if (password == null) {
            throw new IllegalStateException(
                    "OrangeHRM password is not configured. Supply credentials externally via "
                            + "-Dapp.password=<password> or the APP_PASSWORD environment variable.");
        }
        return password;
    }
}
