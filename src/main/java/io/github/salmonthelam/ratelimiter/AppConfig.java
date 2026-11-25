package io.github.salmonthelam.ratelimiter;

import java.util.Properties;

public class AppConfig {
    
    private final Properties properties = new Properties();

    public AppConfig(String resourceName) {
        try (var inputStream = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (inputStream != null) {
                properties.load(inputStream);
            }
        } catch (Exception e) {
            System.out.println("Could not load the properties file: ".concat(resourceName));
        }
    }

    public String getString(String key, String defaultValue) {
        var value = properties.getProperty(key);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    public int getInt(String key, int defaultValue) {
        var value = getString(key, String.valueOf(defaultValue));
        return Integer.parseInt(value);
    }

    public long getLong(String key, long defaultValue) {
        var value = getString(key, String.valueOf(defaultValue));
        return Long.parseLong(value);
    }
}