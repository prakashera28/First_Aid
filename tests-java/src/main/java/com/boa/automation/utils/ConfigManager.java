package com.boa.automation.utils;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ConfigManager {

    private static final Logger log = LoggerFactory.getLogger(ConfigManager.class);
    private static final Dotenv dotenv = loadDotenv();

    private ConfigManager() {}

    private static Dotenv loadDotenv() {
        try {
            return Dotenv.configure().ignoreIfMissing().load();
        } catch (DotenvException e) {
            log.warn("No .env file found — relying on system properties and environment variables");
            return Dotenv.configure().ignoreIfMissing().load();
        }
    }

    public static String get(String key) {
        // Priority: system property → environment variable → .env file → empty string
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isEmpty()) return sysProp;

        String envVar = System.getenv(key);
        if (envVar != null && !envVar.isEmpty()) return envVar;

        String dotenvVal = dotenv.get(key, "");
        return dotenvVal;
    }

    public static String get(String key, String defaultValue) {
        String val = get(key);
        return (val == null || val.isEmpty()) ? defaultValue : val;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String val = get(key);
        if (val == null || val.isEmpty()) return defaultValue;
        return Boolean.parseBoolean(val);
    }

    // Convenience accessors
    public static String getBrowser()  { return get("browser", "chromium"); }
    public static boolean isHeadless() { return getBoolean("headless", true); }
    public static String getBaseUrl()  { return get("base.url", "https://www.bankofamerica.com"); }
    public static String getLoginUrl() { return get("login.url", "https://secure.bankofamerica.com/login/sign-in/signIn.go"); }
    public static String getBoaUserId()   { return get("BOA_USER_ID", ""); }
    public static String getBoaPassword() { return get("BOA_PASSWORD", ""); }
}
