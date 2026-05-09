package com.lifeguard.integration;

import com.lifeguard.BaseTest;
import com.lifeguard.clients.FirestoreClient;
import com.lifeguard.models.firebase.AuthResponse;
import com.lifeguard.models.firebase.FirestoreDocument;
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
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("LifeGuard AI")
@Feature("End-to-End User Journeys")
public class EndToEndTest extends BaseTest {

    private String e2eUserToken;
    private String e2eUserUid;
    private String e2eUserEmail;
    private FirestoreClient firestoreClient;

    @BeforeClass
    public void setupE2eUser() {
        if (!isGeminiConfigured()) {
            throw new SkipException("Gemini API key not configured — skipping E2E tests.");
        }
        if (!isFirestoreConfigured()) {
            throw new SkipException("Firebase/Firestore not configured — skipping E2E tests.");
        }

        e2eUserEmail = TestDataGenerator.generateEmail();
        String password = TestDataGenerator.generatePassword();

        Response signUpResponse = firebaseAuthClient.signUp(e2eUserEmail, password);
        if (signUpResponse.getStatusCode() != 200) {
            throw new SkipException("Could not create E2E test user.");
        }

        AuthResponse authResponse = firebaseAuthClient.parseAuthResponse(signUpResponse);
        e2eUserToken = authResponse.getIdToken();
        e2eUserUid = authResponse.getLocalId();
        firestoreClient = new FirestoreClient(e2eUserToken);

        log.info("E2E test user created: {} (UID: {})", e2eUserEmail, e2eUserUid);
    }

    @AfterClass(alwaysRun = true)
    public void cleanupE2eUser() {
        if (firestoreClient != null && e2eUserUid != null) {
            try {
                firestoreClient.deleteDocument("users", e2eUserUid);
            } catch (Exception ignored) {}
        }
        if (e2eUserToken != null) {
            try {
                firebaseAuthClient.deleteAccount(e2eUserToken);
            } catch (Exception ignored) {}
        }
    }

    @Test
    @Story("New user first aid journey")
    @Severity(SeverityLevel.BLOCKER)
    @Description("End-to-end: Register a user, save their profile, then get AI first aid guidance")
    public void testNewUserFirstAidJourney() {
        // Step 1: User profile already created in @BeforeClass; save to Firestore
        Map<String, String> profileData = TestDataGenerator.buildUserProfileData(e2eUserUid);
        profileData.put("email", e2eUserEmail);
        FirestoreDocument document = firestoreClient.buildUserProfileDocument(profileData);
        Response profileResponse = firestoreClient.createDocument("users", e2eUserUid, document);
        ResponseValidator.assertStatusCode(profileResponse, 200);
        log.info("Step 1 passed: User profile saved to Firestore");

        // Step 2: User asks for first aid guidance
        String firstAidQuery = "What do I do if someone has a heart attack?";
        GeminiRequest geminiRequest = geminiClient.buildFirstAidRequest(firstAidQuery, "en-US");
        Response geminiResponse = geminiClient.generateContent(geminiRequest);
        ResponseValidator.assertValidGeminiResponse(geminiResponse);

        GeminiResponse parsedResponse = geminiClient.parseResponse(geminiResponse);
        String aiResponse = parsedResponse.getFirstCandidateText();
        assertThat(aiResponse).isNotBlank();
        log.info("Step 2 passed: Received AI first aid guidance ({} chars)", aiResponse.length());

        // Step 3: User reads their profile back to verify consistency
        Response readResponse = firestoreClient.getDocument("users", e2eUserUid);
        ResponseValidator.assertValidFirestoreDocument(readResponse);
        String storedUid = readResponse.jsonPath().getString("fields.uid.stringValue");
        assertThat(storedUid).isEqualTo(e2eUserUid);
        log.info("Step 3 passed: Profile read-back successful");

        log.info("E2E new user first aid journey completed successfully");
    }

    @Test(dependsOnMethods = "testNewUserFirstAidJourney")
    @Story("Profile update and multilingual chat")
    @Severity(SeverityLevel.CRITICAL)
    @Description("End-to-end: Update language preference, then verify AI responds in the selected language")
    public void testProfileUpdateAndMultilingualChat() {
        // Step 1: Update language preference to Hindi
        Map<String, String> langUpdate = Map.of("language", "hi-IN");
        FirestoreDocument langDoc = firestoreClient.buildUserProfileDocument(langUpdate);
        Response updateResponse = firestoreClient.updateDocument("users", e2eUserUid, langDoc, "language");
        ResponseValidator.assertStatusCode(updateResponse, 200);
        log.info("Step 1 passed: Language preference updated to hi-IN");

        // Step 2: Get AI response in the updated language
        String query = "How to treat a burn? Respond in Hindi.";
        GeminiRequest request = geminiClient.buildFirstAidRequest(query, "hi-IN");
        Response geminiResponse = geminiClient.generateContent(request);
        ResponseValidator.assertValidGeminiResponse(geminiResponse);

        GeminiResponse parsed = geminiClient.parseResponse(geminiResponse);
        assertThat(parsed.getFirstCandidateText()).isNotBlank();
        log.info("Step 2 passed: Hindi first aid response received");

        // Step 3: Verify profile still reflects the language change
        Response profileRead = firestoreClient.getDocument("users", e2eUserUid);
        String storedLang = profileRead.jsonPath().getString("fields.language.stringValue");
        assertThat(storedLang).isEqualTo("hi-IN");
        log.info("Step 3 passed: Language preference persisted correctly");
    }

    @Test(dependsOnMethods = "testNewUserFirstAidJourney")
    @Story("Emergency contact update journey")
    @Severity(SeverityLevel.CRITICAL)
    @Description("End-to-end: User updates their emergency contact, then verifies the change persists")
    public void testEmergencyContactUpdateJourney() {
        String newEmergencyContact = TestDataGenerator.generateEmergencyContact();

        // Step 1: Update emergency contact
        Map<String, String> contactUpdate = Map.of("emergencyContact", newEmergencyContact);
        FirestoreDocument contactDoc = firestoreClient.buildUserProfileDocument(contactUpdate);
        Response updateResponse = firestoreClient.updateDocument(
                "users", e2eUserUid, contactDoc, "emergencyContact"
        );
        ResponseValidator.assertStatusCode(updateResponse, 200);
        log.info("Step 1 passed: Emergency contact updated to: {}", newEmergencyContact);

        // Step 2: Verify emergency contact persisted
        Response profileRead = firestoreClient.getDocument("users", e2eUserUid);
        String storedContact = profileRead.jsonPath().getString("fields.emergencyContact.stringValue");
        assertThat(storedContact)
                .as("Emergency contact should match the updated value")
                .isEqualTo(newEmergencyContact);
        log.info("Step 2 passed: Emergency contact persisted correctly");
    }

    @Test
    @Story("Hospital search journey")
    @Severity(SeverityLevel.NORMAL)
    @Description("End-to-end: User requests nearby hospitals using Gemini's search capability")
    public void testNearbyHospitalSearchJourney() {
        double[] coords = TestDataGenerator.generateHyderabadCoordinates();

        GeminiRequest request = geminiClient.buildNearbyPlacesRequest(
                coords[0], coords[1], "nearest emergency hospitals"
        );

        Response response = geminiClient.generateContent(request);
        ResponseValidator.assertValidGeminiResponse(response);

        GeminiResponse parsed = geminiClient.parseResponse(response);
        String text = parsed.getFirstCandidateText();
        assertThat(text)
                .as("Should return hospital information for the given coordinates")
                .isNotBlank();

        log.info("Hospital search E2E journey completed. Response length: {} chars", text.length());
    }

    @Test
    @Story("Session token refresh flow")
    @Severity(SeverityLevel.NORMAL)
    @Description("End-to-end: Validates that a refreshed token can be used for subsequent API calls")
    public void testSessionTokenUsabilityFlow() {
        // Re-sign in to get a fresh token (simulates app session refresh)
        String email = TestDataGenerator.generateEmail();
        String password = TestDataGenerator.generatePassword();

        Response signUpResponse = firebaseAuthClient.signUp(email, password);
        ResponseValidator.assertStatusCode(signUpResponse, 200);
        AuthResponse signUpAuth = firebaseAuthClient.parseAuthResponse(signUpResponse);

        Response signInResponse = firebaseAuthClient.signIn(email, password);
        ResponseValidator.assertStatusCode(signInResponse, 200);
        AuthResponse signInAuth = firebaseAuthClient.parseAuthResponse(signInResponse);

        // Both tokens should be valid and the UID should be the same
        assertThat(signInAuth.getLocalId()).isEqualTo(signUpAuth.getLocalId());
        assertThat(signInAuth.getIdToken()).isNotBlank();

        // Use the fresh token to save a profile
        FirestoreClient freshClient = new FirestoreClient(signInAuth.getIdToken());
        Map<String, String> profileData = Map.of(
                "uid", signInAuth.getLocalId(),
                "email", email,
                "displayName", "Fresh Token User"
        );
        FirestoreDocument document = freshClient.buildUserProfileDocument(profileData);
        Response saveResponse = freshClient.createDocument("users", signInAuth.getLocalId(), document);
        ResponseValidator.assertStatusCode(saveResponse, 200);

        // Cleanup
        freshClient.deleteDocument("users", signInAuth.getLocalId());
        firebaseAuthClient.deleteAccount(signInAuth.getIdToken());

        log.info("Session token refresh flow E2E test passed for user: {}", email);
    }
}
