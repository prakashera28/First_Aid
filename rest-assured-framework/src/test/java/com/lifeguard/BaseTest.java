package com.lifeguard;

import com.lifeguard.clients.FirebaseAuthClient;
import com.lifeguard.clients.GeminiApiClient;
import com.lifeguard.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.BeforeTest;

public abstract class BaseTest {

    protected static final Logger log = LogManager.getLogger(BaseTest.class);

    protected GeminiApiClient geminiClient;
    protected FirebaseAuthClient firebaseAuthClient;

    @BeforeSuite(alwaysRun = true)
    public void globalSetup() {
        log.info("============================================");
        log.info("LifeGuard AI API Test Suite Starting");
        log.info("Environment: {}", ConfigManager.getConfig().testEnvironment());
        log.info("Gemini Model: {}", ConfigManager.getConfig().geminiModel());
        log.info("============================================");

        RestAssured.config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", 30000)
                        .setParam("http.socket.timeout", 60000));
    }

    @BeforeTest(alwaysRun = true)
    public void setupClients() {
        geminiClient = new GeminiApiClient();
        firebaseAuthClient = new FirebaseAuthClient();
    }

    @AfterSuite(alwaysRun = true)
    public void globalTeardown() {
        log.info("============================================");
        log.info("LifeGuard AI API Test Suite Completed");
        log.info("============================================");
    }

    protected boolean isGeminiConfigured() {
        String apiKey = ConfigManager.getConfig().geminiApiKey();
        return apiKey != null && !apiKey.isBlank();
    }

    protected boolean isFirebaseConfigured() {
        String apiKey = ConfigManager.getConfig().firebaseApiKey();
        return apiKey != null && !apiKey.isBlank();
    }

    protected boolean isFirestoreConfigured() {
        String projectId = ConfigManager.getConfig().firebaseProjectId();
        return isFirebaseConfigured() && projectId != null && !projectId.isBlank();
    }
}
