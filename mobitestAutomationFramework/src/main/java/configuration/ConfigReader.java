package configuration;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.Map;

public class ConfigReader {
    private static Map<String, Object> config;

    public static void loadConfig() {
        ObjectMapper mapper = new ObjectMapper();
        try {
            config = mapper.readValue(new File("config.yml"), new TypeReference<Map<String, Object>>() {});
            System.out.println("Configuration loaded successfully.");
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration from YAML file", e);
        }
    }

    public static String get(String key) {
        Object value = config.get(key);
        return value != null ? value.toString() : null;
    }

    public static Map<String, String> getMap(String key) {
        Object value = config.get(key);
        return value instanceof Map ? (Map<String, String>) value : null;
    }
}
