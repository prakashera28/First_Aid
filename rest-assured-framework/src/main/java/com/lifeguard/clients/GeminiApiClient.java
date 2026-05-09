package com.lifeguard.clients;

import com.lifeguard.config.ConfigManager;
import com.lifeguard.models.gemini.GeminiRequest;
import com.lifeguard.models.gemini.GeminiResponse;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Collections;
import java.util.List;

public class GeminiApiClient {

    private static final Logger log = LogManager.getLogger(GeminiApiClient.class);

    private final RequestSpecification requestSpec;
    private final String apiKey;
    private final String model;

    public GeminiApiClient() {
        this.apiKey = ConfigManager.getConfig().geminiApiKey();
        this.model = ConfigManager.getConfig().geminiModel();

        this.requestSpec = new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getConfig().geminiBaseUrl())
                .setContentType(ContentType.JSON)
                .addQueryParam("key", apiKey)
                .addFilter(new AllureRestAssured())
                .log(LogDetail.ALL)
                .build();
    }

    /**
     * Generates content using the Gemini model with optional tools.
     */
    public Response generateContent(GeminiRequest request) {
        log.info("Sending request to Gemini API - model: {}", model);
        return RestAssured.given()
                .spec(requestSpec)
                .body(request)
                .when()
                .post("/models/{model}:generateContent", model);
    }

    /**
     * Builds a simple single-turn chat request with a user message.
     */
    public GeminiRequest buildSimpleRequest(String userMessage) {
        GeminiRequest.Part part = GeminiRequest.Part.builder().text(userMessage).build();
        GeminiRequest.Content content = GeminiRequest.Content.builder()
                .role("user")
                .parts(Collections.singletonList(part))
                .build();
        return GeminiRequest.builder()
                .contents(Collections.singletonList(content))
                .build();
    }

    /**
     * Builds a first aid chat request with system instruction and Google Search grounding.
     */
    public GeminiRequest buildFirstAidRequest(String userMessage, String language) {
        String systemPrompt = buildFirstAidSystemPrompt(language);

        GeminiRequest.Part systemPart = GeminiRequest.Part.builder().text(systemPrompt).build();
        GeminiRequest.SystemInstruction systemInstruction = GeminiRequest.SystemInstruction.builder()
                .parts(Collections.singletonList(systemPart))
                .build();

        GeminiRequest.Part userPart = GeminiRequest.Part.builder().text(userMessage).build();
        GeminiRequest.Content userContent = GeminiRequest.Content.builder()
                .role("user")
                .parts(Collections.singletonList(userPart))
                .build();

        GeminiRequest.Tool googleSearchTool = GeminiRequest.Tool.builder()
                .googleSearch(new GeminiRequest.GoogleSearch())
                .build();

        return GeminiRequest.builder()
                .contents(Collections.singletonList(userContent))
                .systemInstruction(systemInstruction)
                .tools(Collections.singletonList(googleSearchTool))
                .build();
    }

    /**
     * Builds a multi-turn conversation request from chat history.
     */
    public GeminiRequest buildMultiTurnRequest(List<GeminiRequest.Content> history, String newMessage) {
        GeminiRequest.Part newPart = GeminiRequest.Part.builder().text(newMessage).build();
        GeminiRequest.Content newContent = GeminiRequest.Content.builder()
                .role("user")
                .parts(Collections.singletonList(newPart))
                .build();

        List<GeminiRequest.Content> contents = new java.util.ArrayList<>(history);
        contents.add(newContent);

        return GeminiRequest.builder()
                .contents(contents)
                .build();
    }

    /**
     * Builds a nearby places request using the Gemini maps tool context.
     */
    public GeminiRequest buildNearbyPlacesRequest(double lat, double lon, String query) {
        String prompt = String.format(
                "Find %s near coordinates latitude: %f, longitude: %f. " +
                "Return a JSON array with name, address, rating, and location (latitude/longitude) for each place.",
                query, lat, lon
        );

        GeminiRequest.Part part = GeminiRequest.Part.builder().text(prompt).build();
        GeminiRequest.Content content = GeminiRequest.Content.builder()
                .role("user")
                .parts(Collections.singletonList(part))
                .build();

        GeminiRequest.Tool searchTool = GeminiRequest.Tool.builder()
                .googleSearch(new GeminiRequest.GoogleSearch())
                .build();

        return GeminiRequest.builder()
                .contents(Collections.singletonList(content))
                .tools(Collections.singletonList(searchTool))
                .build();
    }

    /**
     * Deserializes the response body to a GeminiResponse object.
     */
    public GeminiResponse parseResponse(Response response) {
        return response.then().extract().as(GeminiResponse.class);
    }

    private String buildFirstAidSystemPrompt(String language) {
        return "You are LifeGuard AI, an expert emergency first aid assistant. " +
               "Provide clear, step-by-step first aid guidance. " +
               "Always remind users to call emergency services (ambulance/112/911) for serious emergencies. " +
               "Be concise but thorough. Use numbered steps for procedures. " +
               "Language: " + language + ". " +
               "Format responses in markdown for readability.";
    }
}
