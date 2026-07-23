package com.booking.uitests.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Resolves the frontend and API base URLs plus headless mode, so the suite
 * runs unchanged against a local dev server or a deployed instance (e.g. an
 * AWS EC2 dummy URL).
 *
 * Resolution order per value: JVM system property, then env var, then
 * config.properties, then a hardcoded default.
 */
public final class UiTestConfig {

    private static final Properties FILE_PROPS = loadPropertiesFile();

    private UiTestConfig() {
    }

    public static String frontendUrl() {
        return strip(resolve("frontendUrl", "BOOKING_FRONTEND_URL", "frontend.url", "http://localhost:5173"));
    }

    public static String apiUrl() {
        return strip(resolve("apiUrl", "BOOKING_API_URL", "api.url", "http://localhost:8080"));
    }

    public static boolean headless() {
        return Boolean.parseBoolean(resolve("headless", "BOOKING_UI_HEADLESS", "headless", "true"));
    }

    private static String resolve(String systemPropertyKey, String envVarKey, String fileKey, String fallback) {
        String fromSystemProperty = System.getProperty(systemPropertyKey);
        if (isSet(fromSystemProperty)) {
            return fromSystemProperty;
        }

        String fromEnv = System.getenv(envVarKey);
        if (isSet(fromEnv)) {
            return fromEnv;
        }

        String fromFile = FILE_PROPS.getProperty(fileKey);
        if (isSet(fromFile)) {
            return fromFile;
        }

        return fallback;
    }

    private static Properties loadPropertiesFile() {
        Properties props = new Properties();
        try (InputStream in = UiTestConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            // fall through with an empty Properties - defaults still apply
        }
        return props;
    }

    private static boolean isSet(String value) {
        return value != null && !value.isBlank() && !value.startsWith("${");
    }

    private static String strip(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
