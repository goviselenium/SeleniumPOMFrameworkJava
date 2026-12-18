package com.framework.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads and exposes typed configuration values.
 *
 * <p>Resolution order (highest wins):
 * <ol>
 *   <li>System properties (e.g. {@code -Dbrowser=firefox}) — allows per-run overrides
 *       and secret injection from CI environment variables.</li>
 *   <li>Environment overlay file {@code config-<env>.properties} when {@code -Denv=qa}
 *       (or similar) is passed. Missing overlay files are ignored.</li>
 *   <li>Base {@code config.properties} on the classpath.</li>
 * </ol>
 */
public final class ConfigReader {

    private static final String DEFAULT_ENV = "dev";
    private static final Properties PROPERTIES = new Properties();

    static {
        load("config.properties");
        String env = System.getProperty("env", DEFAULT_ENV);
        if (!DEFAULT_ENV.equals(env)) {
            load("config-" + env + ".properties");
        }
    }

    private ConfigReader() {
    }

    private static void load(String resource) {
        try (InputStream in = Thread.currentThread().getContextClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                return;
            }
            PROPERTIES.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read " + resource + " from the classpath", e);
        }
    }

    /**
     * Returns the value for a key, or fails fast when it is missing.
     *
     * @param key configuration key, e.g. {@code baseUrl}
     * @return resolved value, checking system properties before the property files
     * @throws IllegalStateException when the key is defined nowhere
     */
    public static String get(String key) {
        String value = System.getProperty(key, PROPERTIES.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing configuration value for key: " + key);
        }
        return value;
    }

    /**
     * Returns the value for a key with a fallback default.
     *
     * @param key          configuration key
     * @param defaultValue returned when the key is defined nowhere
     * @return resolved value or {@code defaultValue}
     */
    public static String get(String key, String defaultValue) {
        return System.getProperty(key, PROPERTIES.getProperty(key, defaultValue));
    }

    /**
     * Returns a configuration value parsed as an int.
     *
     * @param key configuration key
     * @return the int value
     */
    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    /**
     * Returns a configuration value parsed as a boolean ({@code true}/{@code false}).
     *
     * @param key configuration key
     * @return the boolean value
     */
    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }
}
