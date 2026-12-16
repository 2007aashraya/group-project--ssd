package StringFormatterApp.shared;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Reads settings from a config file such as server.properties or client.properties.
 * <p>
 * The files use the normal Java "key=value" format. If the file is missing,
 * or a setting is missing or not a valid number, the default value is used,
 * so the program still starts.
 * See the System Design Specification, section 8.
 * <p>
 * Example:
 * <pre>
 *     ConfigReader config = new ConfigReader(Protocol.SERVER_CONFIG_FILE);
 *     int port = config.getInt("port", Protocol.DEFAULT_PORT);
 * </pre>
 *
 * @author System Architect
 * @version 1.0
 */
public class ConfigReader {

    /** The settings read from the file. */
    private final Properties properties;

    /**
     * Reads the given config file. If it cannot be read, a message is
     * printed and all settings will use their default values.
     *
     * @param fileName the name of the config file, for example "server.properties"
     */
    public ConfigReader(String fileName) {
        properties = new Properties();
        try (FileInputStream in = new FileInputStream(fileName)) {
            properties.load(in);
        } catch (IOException e) {
            System.out.println("Config file '" + fileName + "' not found - using default settings");
        }
    }

    /**
     * Gets a text setting.
     *
     * @param key          the name of the setting, for example "host"
     * @param defaultValue the value to use if the setting is missing
     * @return the setting's value, or the default value
     */
    public String getString(String key, String defaultValue) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }

    /**
     * Gets a whole-number setting.
     *
     * @param key          the name of the setting, for example "port"
     * @param defaultValue the value to use if the setting is missing or not a number
     * @return the setting's value, or the default value
     */
    public int getInt(String key, int defaultValue) {
        String value = getString(key, null);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            System.out.println("Setting '" + key + "' is not a number - using " + defaultValue);
            return defaultValue;
        }
    }
}
