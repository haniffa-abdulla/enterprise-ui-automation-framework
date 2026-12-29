package com.automation.core.utils;

import com.automation.core.config.ConfigManager;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Generates synthetic, collision-resistant test identifiers (usernames, employee IDs,
 * synthetic email addresses, and timestamp tokens). Never generates real personal data.
 */
public final class DataGeneratorUtils {

    private static final DateTimeFormatter COMPACT_TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final String ALPHANUMERIC = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private DataGeneratorUtils() {
    }

    /**
     * Returns a compact timestamp string formatted as {@code yyyyMMddHHmmssSSS}.
     */
    public static String uniqueTimestamp() {
        return LocalDateTime.now().format(COMPACT_TIMESTAMP);
    }

    /**
     * Generates a unique identifier combining a sanitized prefix, timestamp, and random suffix.
     *
     * @param prefix label prefix (defaults to {@code "id"} if blank)
     * @return unique identifier string
     */
    public static String uniqueId(String prefix) {
        String safePrefix = sanitizeToken(prefix, "id");
        return safePrefix + "_" + uniqueTimestamp() + "_" + randomAlphanumeric(4);
    }

    /**
     * Generates a unique, lowercase synthetic username suitable for test user creation.
     *
     * @param prefix username prefix (defaults to {@code "qauser"} if blank)
     * @return synthetic username (e.g., {@code qauser_20261216_a9f3})
     */
    public static String uniqueUsername(String prefix) {
        String safePrefix = sanitizeToken(prefix, "qauser");
        String shortTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMddHHmmss"));
        return safePrefix + "_" + shortTime + "_" + randomAlphanumeric(4);
    }

    /**
     * Generates a unique synthetic 8-character numeric employee ID (e.g., {@code 48291037}).
     *
     * @return 8-digit synthetic employee ID
     */
    public static String uniqueEmployeeId() {
        int value = 10_000_000 + RANDOM.nextInt(90_000_000);
        return String.valueOf(value);
    }

    /**
     * Generates a synthetic email address using the configured safe test domain
     * ({@code test.email.domain}, defaulting to RFC 2606 {@code example.com}).
     *
     * @param prefix local-part prefix (defaults to {@code "qatest"} if blank)
     * @return synthetic email address
     */
    public static String uniqueEmail(String prefix) {
        return uniqueEmail(prefix, ConfigManager.getInstance().getTestEmailDomain());
    }

    /**
     * Generates a synthetic email address using the specified safe test domain.
     *
     * @param prefix local-part prefix
     * @param domain test email domain (defaults to {@code example.com} if blank)
     * @return synthetic email address
     */
    public static String uniqueEmail(String prefix, String domain) {
        String safePrefix = sanitizeToken(prefix, "qatest");
        String safeDomain = (domain == null || domain.trim().isEmpty())
                ? "example.com"
                : domain.trim().toLowerCase(Locale.ROOT);
        return safePrefix + "." + uniqueTimestamp() + "." + randomAlphanumeric(4) + "@" + safeDomain;
    }

    private static String sanitizeToken(String raw, String fallback) {
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        String sanitized = raw.trim()
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_+|_+$", "");
        return sanitized.isEmpty() ? fallback : sanitized;
    }

    private static String randomAlphanumeric(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHANUMERIC.charAt(RANDOM.nextInt(ALPHANUMERIC.length())));
        }
        return sb.toString();
    }
}
