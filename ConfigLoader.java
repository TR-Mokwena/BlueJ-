package extension.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * ConfigLoader - Reads configuration values from {@code config.properties}.
 *
 * Search order (first match wins):
 *  1. {@code config.properties} in the current working directory
 *     (usually the BlueJ installation directory or the extension's own dir)
 *  2. {@code config.properties} on the classpath (inside the JAR itself)
 *
 * This two-step strategy lets users override defaults by placing their own
 * {@code config.properties} alongside the extension JAR, without needing to
 * re-package it.
 *
 * Example {@code config.properties}:
 * <pre>
 * OPENROUTER_API_KEY=sk-or-v1-xxxxxxxxxxxxxxxx
 * </pre>
 */
public final class ConfigLoader {

    // -------------------------------------------------------------------------
    // Constants
    // -------------------------------------------------------------------------

    /** Name of the properties file we look for. */
    private static final String CONFIG_FILE = "config.properties";

    /** Property key for the OpenRouter API key. */
    private static final String KEY_API_KEY = "OPENROUTER_API_KEY";

    // -------------------------------------------------------------------------
    // Cached properties
    // -------------------------------------------------------------------------

    /**
     * Lazily loaded properties – populated on first call to any getter.
     * Volatile ensures visibility across threads (Java memory model).
     */
    private static volatile Properties cachedProperties;

    // Private constructor – utility class should not be instantiated.
    private ConfigLoader() {}

    // -------------------------------------------------------------------------
    // Public getters
    // -------------------------------------------------------------------------

    /**
     * Retrieve the OpenRouter API key.
     *
     * @return the key string, or {@code null} if the property is not defined
     */
    public static String getApiKey() {
        return getProperty(KEY_API_KEY);
    }

    /**
     * Retrieve an arbitrary property value by key.
     *
     * @param key the property name
     * @return the value, or {@code null} if not found
     */
    public static String getProperty(String key) {
        return loadProperties().getProperty(key);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Load (or return cached) properties from {@code config.properties}.
     *
     * Thread-safe via double-checked locking on {@link #cachedProperties}.
     *
     * @return the loaded {@link Properties} object (never null, may be empty)
     */
    private static Properties loadProperties() {
        if (cachedProperties == null) {
            synchronized (ConfigLoader.class) {
                if (cachedProperties == null) {
                    cachedProperties = readProperties();
                }
            }
        }
        return cachedProperties;
    }

    /**
     * Attempt to read properties from the filesystem first, then from the JAR.
     *
     * @return populated {@link Properties}, or an empty one if neither source
     *         could be read (errors are printed to stderr, not thrown)
     */
    private static Properties readProperties() {
        Properties props = new Properties();

        // --- 1. Try filesystem (current working directory) ------------------
        Path fsPath = Paths.get(CONFIG_FILE);
        if (Files.exists(fsPath)) {
            try (InputStream is = Files.newInputStream(fsPath)) {
                props.load(is);
                System.out.println("[BlueJ AI Assistant] Loaded config from: " + fsPath.toAbsolutePath());
                return props;
            } catch (IOException ex) {
                System.err.println("[BlueJ AI Assistant] Failed to read filesystem config: " + ex.getMessage());
            }
        }

        // --- 2. Fall back to classpath (inside JAR) -------------------------
        try (InputStream is = ConfigLoader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (is != null) {
                props.load(is);
                System.out.println("[BlueJ AI Assistant] Loaded config from classpath.");
            } else {
                System.err.println("[BlueJ AI Assistant] config.properties not found on filesystem or classpath.");
            }
        } catch (IOException ex) {
            System.err.println("[BlueJ AI Assistant] Failed to read classpath config: " + ex.getMessage());
        }

        return props;
    }
}
