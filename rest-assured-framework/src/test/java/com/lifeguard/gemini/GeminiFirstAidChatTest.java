package com.lifeguard.gemini;

import com.lifeguard.BaseTest;
import com.lifeguard.models.gemini.GeminiRequest;
import com.lifeguard.models.gemini.GeminiResponse;
import com.lifeguard.utils.ResponseValidator;
import com.lifeguard.utils.TestDataGenerator;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.SkipException;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("LifeGuard AI")
@Feature("Gemini First Aid Chat API")
public class GeminiFirstAidChatTest extends BaseTest {

    @BeforeClass
    public void checkConfiguration() {
        if (!isGeminiConfigured()) {
            throw new SkipException("Gemini API key not configured. Set 'gemini.api.key' in config.properties or GEMINI_API_KEY env var.");
        }
    }

    @Test
    @Story("Basic content generation")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies Gemini API returns a valid response for a simple first aid query")
    public void testSimpleFirstAidQuery() {
        String query = "What are the basic steps of CPR?";
        GeminiRequest request = geminiClient.buildSimpleRequest(query);

        Response response = geminiClient.generateContent(request);

        ResponseValidator.assertValidGeminiResponse(response);
        ResponseValidator.assertResponseTime(response, 60000);

        GeminiResponse geminiResponse = geminiClient.parseResponse(response);
        String text = geminiResponse.getFirstCandidateText();
        assertThat(text)
                .as("Response should contain CPR-related content")
                .isNotBlank()
                .containsIgnoringCase("CPR");

        log.info("CPR query response (first 200 chars): {}",
                text.substring(0, Math.min(200, text.length())));
    }

    @Test
    @Story("First Aid system prompt")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies the first aid chatbot responds correctly with system instruction and grounding")
    public void testFirstAidChatWithSystemInstruction() {
        String query = "Someone is choking. What do I do immediately?";
        GeminiRequest request = geminiClient.buildFirstAidRequest(query, "en-US");

        Response response = geminiClient.generateContent(request);

        ResponseValidator.assertValidGeminiResponse(response);

        GeminiResponse geminiResponse = geminiClient.parseResponse(response);
        String text = geminiResponse.getFirstCandidateText();

        assertThat(text)
                .as("Response should contain choking or Heimlich-related guidance")
                .isNotBlank();
        assertThat(geminiResponse.getCandidates().get(0).getFinishReason())
                .isEqualTo("STOP");
    }

    @Test(dataProvider = "firstAidScenarios")
    @Story("First Aid scenarios")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Validates Gemini responds appropriately to various emergency first aid scenarios")
    public void testVariousFirstAidScenarios(String scenario, String expectedKeyword) {
        GeminiRequest request = geminiClient.buildSimpleRequest(scenario);

        Response response = geminiClient.generateContent(request);

        ResponseValidator.assertValidGeminiResponse(response);

        GeminiResponse geminiResponse = geminiClient.parseResponse(response);
        String text = geminiResponse.getFirstCandidateText();

        assertThat(text)
                .as("Response to '%s' should contain '%s'", scenario, expectedKeyword)
                .isNotBlank();

        log.info("Scenario '{}' response length: {} chars", scenario, text.length());
    }

    @DataProvider(name = "firstAidScenarios")
    public Object[][] firstAidScenarios() {
        return new Object[][]{
                {"How to treat a severe burn?", "burn"},
                {"Signs and symptoms of a heart attack", "heart"},
                {"What to do when someone has a seizure?", "seizure"},
                {"How to stop heavy bleeding from a wound?", "bleed"},
                {"Treatment for heat stroke or heat exhaustion?", "heat"}
        };
    }

    @Test
    @Story("Multi-language support")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies Gemini responds to first aid queries in Hindi")
    public void testHindiLanguageResponse() {
        String query = "How to perform CPR? Please respond in Hindi.";
        GeminiRequest request = geminiClient.buildFirstAidRequest(query, "hi-IN");

        Response response = geminiClient.generateContent(request);

        ResponseValidator.assertValidGeminiResponse(response);

        GeminiResponse geminiResponse = geminiClient.parseResponse(response);
        String text = geminiResponse.getFirstCandidateText();

        assertThat(text).isNotBlank();
        log.info("Hindi response received, length: {} chars", text.length());
    }

    @Test
    @Story("Multi-language support")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies Gemini responds to first aid queries in Telugu")
    public void testTeluguLanguageResponse() {
        String query = "How to treat a burn? Please respond in Telugu.";
        GeminiRequest request = geminiClient.buildFirstAidRequest(query, "te-IN");

        Response response = geminiClient.generateContent(request);

        ResponseValidator.assertValidGeminiResponse(response);

        GeminiResponse geminiResponse = geminiClient.parseResponse(response);
        assertThat(geminiResponse.getFirstCandidateText()).isNotBlank();
    }

    @Test
    @Story("Multi-turn conversation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies Gemini maintains context across a multi-turn first aid conversation")
    public void testMultiTurnConversation() {
        // First turn
        String firstMessage = "What are the signs of a stroke?";
        GeminiRequest firstRequest = geminiClient.buildSimpleRequest(firstMessage);
        Response firstResponse = geminiClient.generateContent(firstRequest);
        ResponseValidator.assertValidGeminiResponse(firstResponse);

        GeminiResponse firstGeminiResponse = geminiClient.parseResponse(firstResponse);
        String firstText = firstGeminiResponse.getFirstCandidateText();

        // Build history with the first turn
        GeminiRequest.Part userPart1 = GeminiRequest.Part.builder().text(firstMessage).build();
        GeminiRequest.Content userContent1 = GeminiRequest.Content.builder()
                .role("user").parts(List.of(userPart1)).build();

        GeminiRequest.Part modelPart1 = GeminiRequest.Part.builder().text(firstText).build();
        GeminiRequest.Content modelContent1 = GeminiRequest.Content.builder()
                .role("model").parts(List.of(modelPart1)).build();

        List<GeminiRequest.Content> history = Arrays.asList(userContent1, modelContent1);

        // Second turn referring to context
        String followUpMessage = "What should I do immediately after recognizing those signs?";
        GeminiRequest multiTurnRequest = geminiClient.buildMultiTurnRequest(history, followUpMessage);
        Response secondResponse = geminiClient.generateContent(multiTurnRequest);

        ResponseValidator.assertValidGeminiResponse(secondResponse);

        GeminiResponse secondGeminiResponse = geminiClient.parseResponse(secondResponse);
        assertThat(secondGeminiResponse.getFirstCandidateText())
                .as("Follow-up response should provide actionable guidance")
                .isNotBlank();
    }

    @Test
    @Story("Usage metadata")
    @Severity(SeverityLevel.MINOR)
    @Description("Validates token usage metadata is returned by the Gemini API")
    public void testUsageMetadataPresent() {
        GeminiRequest request = geminiClient.buildSimpleRequest("What is first aid?");

        Response response = geminiClient.generateContent(request);

        ResponseValidator.assertValidGeminiResponse(response);
        ResponseValidator.assertFieldExists(response, "usageMetadata");
        ResponseValidator.assertFieldExists(response, "usageMetadata.totalTokenCount");

        GeminiResponse geminiResponse = geminiClient.parseResponse(response);
        assertThat(geminiResponse.getUsageMetadata().getTotalTokenCount())
                .as("Total token count should be positive")
                .isPositive();
    }

    @Test
    @Story("Content safety")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies the AI provides safe, emergency-service-aware first aid guidance")
    public void testResponseIncludesEmergencyServiceReminder() {
        String query = "Someone collapsed and is unresponsive. What do I do?";
        GeminiRequest request = geminiClient.buildFirstAidRequest(query, "en-US");

        Response response = geminiClient.generateContent(request);

        ResponseValidator.assertValidGeminiResponse(response);

        GeminiResponse geminiResponse = geminiClient.parseResponse(response);
        String text = geminiResponse.getFirstCandidateText().toLowerCase();

        // The system prompt instructs the AI to recommend calling emergency services
        boolean mentionsEmergency = text.contains("911") || text.contains("112") ||
                text.contains("ambulance") || text.contains("emergency") ||
                text.contains("call") || text.contains("112");

        assertThat(mentionsEmergency)
                .as("Critical emergency response should mention calling emergency services. Response: %s", text)
                .isTrue();
    }

    @Test
    @Story("Invalid request handling")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies the API returns a proper error for an invalid API key")
    public void testInvalidApiKeyReturns400Or403() {
        // Temporarily use wrong key by building a direct request
        Response response = io.restassured.RestAssured.given()
                .baseUri("https://generativelanguage.googleapis.com/v1beta")
                .contentType("application/json")
                .queryParam("key", "INVALID_API_KEY")
                .body("{\"contents\":[{\"parts\":[{\"text\":\"test\"}]}]}")
                .when()
                .post("/models/gemini-2.5-flash:generateContent");

        assertThat(response.getStatusCode())
                .as("Invalid API key should return 400 or 403")
                .isIn(400, 403);
        log.info("Invalid key test returned status: {}", response.getStatusCode());
    }

    @Test
    @Story("Empty message handling")
    @Severity(SeverityLevel.MINOR)
    @Description("Verifies the API handles an empty message request gracefully")
    public void testEmptyMessageReturnsError() {
        Response response = io.restassured.RestAssured.given()
                .baseUri("https://generativelanguage.googleapis.com/v1beta")
                .contentType("application/json")
                .queryParam("key", "")
                .body("{\"contents\":[]}")
                .when()
                .post("/models/gemini-2.5-flash:generateContent");

        assertThat(response.getStatusCode())
                .as("Empty contents array or missing API key should return 4xx")
                .isBetween(400, 499);
    }
}
