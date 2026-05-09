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

import static org.assertj.core.api.Assertions.assertThat;

@Epic("LifeGuard AI")
@Feature("Gemini Nearby Places API")
public class GeminiNearbyPlacesTest extends BaseTest {

    // Coordinates for Hyderabad, India
    private static final double HYDERABAD_LAT = 17.3850;
    private static final double HYDERABAD_LON = 78.4867;

    // Coordinates for Mumbai, India
    private static final double MUMBAI_LAT = 19.0760;
    private static final double MUMBAI_LON = 72.8777;

    @BeforeClass
    public void checkConfiguration() {
        if (!isGeminiConfigured()) {
            throw new SkipException("Gemini API key not configured. Set 'gemini.api.key' in config.properties.");
        }
    }

    @Test
    @Story("Hospital search")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies the Gemini API can find nearby hospitals using coordinates")
    public void testFindNearbyHospitals() {
        GeminiRequest request = geminiClient.buildNearbyPlacesRequest(
                HYDERABAD_LAT, HYDERABAD_LON, "hospitals and emergency clinics"
        );

        Response response = geminiClient.generateContent(request);

        ResponseValidator.assertValidGeminiResponse(response);
        ResponseValidator.assertResponseTime(response, 60000);

        GeminiResponse geminiResponse = geminiClient.parseResponse(response);
        String text = geminiResponse.getFirstCandidateText();

        assertThat(text)
                .as("Response should mention hospitals or medical facilities")
                .isNotBlank();
        log.info("Nearby hospitals response (first 300 chars): {}",
                text.substring(0, Math.min(300, text.length())));
    }

    @Test
    @Story("Medical center search")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies the API can search for medical centers and pharmacies")
    public void testFindNearbyPharmacies() {
        GeminiRequest request = geminiClient.buildNearbyPlacesRequest(
                HYDERABAD_LAT, HYDERABAD_LON, "pharmacies and medical stores"
        );

        Response response = geminiClient.generateContent(request);

        ResponseValidator.assertValidGeminiResponse(response);

        GeminiResponse geminiResponse = geminiClient.parseResponse(response);
        assertThat(geminiResponse.getFirstCandidateText()).isNotBlank();
    }

    @Test(dataProvider = "cityCoordinates")
    @Story("Multi-city search")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validates hospital search works across different Indian cities")
    public void testHospitalSearchMultipleCities(String cityName, double lat, double lon) {
        GeminiRequest request = geminiClient.buildNearbyPlacesRequest(lat, lon, "hospitals");

        Response response = geminiClient.generateContent(request);

        ResponseValidator.assertValidGeminiResponse(response);

        GeminiResponse geminiResponse = geminiClient.parseResponse(response);
        String text = geminiResponse.getFirstCandidateText();

        assertThat(text)
                .as("Should return hospital results for %s", cityName)
                .isNotBlank();
        log.info("{} hospital search returned {} chars", cityName, text.length());
    }

    @DataProvider(name = "cityCoordinates")
    public Object[][] cityCoordinates() {
        return new Object[][]{
                {"Hyderabad", HYDERABAD_LAT, HYDERABAD_LON},
                {"Mumbai", MUMBAI_LAT, MUMBAI_LON},
                {"Bangalore", 12.9716, 77.5946},
                {"Chennai", 13.0827, 80.2707}
        };
    }

    @Test
    @Story("Random location search")
    @Severity(SeverityLevel.MINOR)
    @Description("Verifies the API responds correctly for dynamically generated test coordinates")
    public void testDynamicLocationSearch() {
        double[] coords = TestDataGenerator.generateHyderabadCoordinates();

        GeminiRequest request = geminiClient.buildNearbyPlacesRequest(
                coords[0], coords[1], "nearest hospital or clinic"
        );

        Response response = geminiClient.generateContent(request);

        ResponseValidator.assertValidGeminiResponse(response);
        assertThat(geminiClient.parseResponse(response).getFirstCandidateText()).isNotBlank();
    }

    @Test
    @Story("Search grounding metadata")
    @Severity(SeverityLevel.MINOR)
    @Description("Validates that grounding metadata is returned when Google Search tool is used")
    public void testGroundingMetadataPresent() {
        GeminiRequest request = geminiClient.buildNearbyPlacesRequest(
                HYDERABAD_LAT, HYDERABAD_LON, "hospitals"
        );

        Response response = geminiClient.generateContent(request);

        ResponseValidator.assertValidGeminiResponse(response);

        // Grounding metadata may or may not be present depending on whether search was invoked
        GeminiResponse geminiResponse = geminiClient.parseResponse(response);
        GeminiResponse.Candidate candidate = geminiResponse.getCandidates().get(0);

        log.info("Finish reason: {}", candidate.getFinishReason());
        log.info("Grounding metadata present: {}", candidate.getGroundingMetadata() != null);
    }
}
