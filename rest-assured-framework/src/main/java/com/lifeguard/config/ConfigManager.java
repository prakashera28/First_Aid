package com.lifeguard.config;

import org.aeonbits.owner.ConfigFactory;

public class ConfigManager {

    private static ApiConfig config;

    private ConfigManager() {}

    public static ApiConfig getConfig() {
        if (config == null) {
            synchronized (ConfigManager.class) {
                if (config == null) {
                    config = ConfigFactory.create(ApiConfig.class, System.getProperties(), System.getenv());
                }
            }
        }
        return config;
    }
}
