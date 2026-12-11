package com.hotelhub.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class AppConfig {
    private final Properties properties;

    public AppConfig(Path file) {
        this.properties = new Properties();
        if (file != null && Files.exists(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                properties.load(in);
            } catch (IOException e) {
                throw new RuntimeException("Could not load config file: " + file, e);
            }
        }
    }

    public String getPaymentProvider() {
        return properties.getProperty("payment.provider", "PAYFAST");
    }

    public String getRoomsFile() {
        return properties.getProperty("rooms.file", "rooms.txt");
    }
}