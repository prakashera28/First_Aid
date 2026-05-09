package com.lifeguard.utils;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static org.assertj.core.api.Assertions.assertThat;

public class ResponseValidator {

    private static final Logger log = LogManager.getLogger(ResponseValidator.class);

    private ResponseValidator() {}

    /**
     * Validates that the response status code matches the expected value.
     */
    public static void assertStatusCode(Response response, int expectedStatusCode) {
        log.info("Validating status code - expected: {}, actual: {}", expectedStatusCode, response.getStatusCode());
        assertThat(response.getStatusCode())
                .as("Expected status code %d but got %d. Body: %s",
                        expectedStatusCode, response.getStatusCode(), response.getBody().asString())
                .isEqualTo(expectedStatusCode);
    }

    /**
     * Validates that the response time is within the acceptable threshold.
     */
    public static void assertResponseTime(Response response, long maxMilliseconds) {
        long responseTime = response.getTime();
        log.info("Response time: {}ms (max allowed: {}ms)", responseTime, maxMilliseconds);
        assertThat(responseTime)
                .as("Response time %dms exceeded maximum allowed %dms", responseTime, maxMilliseconds)
                .isLessThanOrEqualTo(maxMilliseconds);
    }

    /**
     * Validates that the response body contains the given field.
     */
    public static void assertFieldExists(Response response, String jsonPath) {
        Object value = response.jsonPath().get(jsonPath);
        assertThat(value)
                .as("Expected field '%s' to be present in response", jsonPath)
                .isNotNull();
    }

    /**
     * Validates that the response body field equals the expected string value.
     */
    public static void assertFieldEquals(Response response, String jsonPath, String expectedValue) {
        String actualValue = response.jsonPath().getString(jsonPath);
        assertThat(actualValue)
                .as("Field '%s' expected '%s' but was '%s'", jsonPath, expectedValue, actualValue)
                .isEqualTo(expectedValue);
    }

    /**
     * Validates that the response body field is not null or empty.
     */
    public static void assertFieldNotEmpty(Response response, String jsonPath) {
        String value = response.jsonPath().getString(jsonPath);
        assertThat(value)
                .as("Expected field '%s' to be non-empty", jsonPath)
                .isNotBlank();
    }

    /**
     * Validates that the response Content-Type is JSON.
     */
    public static void assertJsonContentType(Response response) {
        String contentType = response.getContentType();
        assertThat(contentType)
                .as("Expected JSON Content-Type but got: %s", contentType)
                .contains("application/json");
    }

    /**
     * Validates a successful Gemini API response structure.
     */
    public static void assertValidGeminiResponse(Response response) {
        assertStatusCode(response, 200);
        assertJsonContentType(response);
        assertFieldExists(response, "candidates");
        assertFieldExists(response, "candidates[0].content");
        assertFieldExists(response, "candidates[0].content.parts");
        assertFieldExists(response, "candidates[0].content.parts[0].text");
        assertFieldNotEmpty(response, "candidates[0].content.parts[0].text");
        log.info("Gemini response validated successfully");
    }

    /**
     * Validates a successful Firebase Auth sign-up/sign-in response.
     */
    public static void assertValidAuthResponse(Response response) {
        assertStatusCode(response, 200);
        assertJsonContentType(response);
        assertFieldNotEmpty(response, "idToken");
        assertFieldNotEmpty(response, "localId");
        assertFieldNotEmpty(response, "email");
        assertFieldNotEmpty(response, "refreshToken");
        log.info("Firebase Auth response validated successfully");
    }

    /**
     * Validates a successful Firestore document response.
     */
    public static void assertValidFirestoreDocument(Response response) {
        assertStatusCode(response, 200);
        assertJsonContentType(response);
        assertFieldExists(response, "name");
        assertFieldExists(response, "fields");
        log.info("Firestore document response validated successfully");
    }

    /**
     * Logs and returns the response body as a string for debugging.
     */
    public static String logAndGetBody(Response response) {
        String body = response.getBody().prettyPrint();
        log.debug("Response body: {}", body);
        return body;
    }
}
