package com.lifeguard.firebase;

import com.lifeguard.BaseTest;
import com.lifeguard.clients.FirestoreClient;
import com.lifeguard.models.firebase.AuthResponse;
import com.lifeguard.models.firebase.FirestoreDocument;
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
@Feature("Firebase Firestore API")
public class FirebaseFirestoreTest extends BaseTest {

    private FirestoreClient firestoreClient;
    private String testUserToken;
    private String testUserUid;
    private String testUserEmail;

    @BeforeClass
    public void setupFirestoreTest() {
        if (!isFirestoreConfigured()) {
            throw new SkipException("Firestore not configured. Set 'firebase.api.key' and 'firebase.project.id' in config.properties.");
        }

        // Create a test user to obtain a valid auth token for Firestore operations
        testUserEmail = TestDataGenerator.generateEmail();
        String password = TestDataGenerator.generatePassword();

        Response signUpResponse = firebaseAuthClient.signUp(testUserEmail, password);
        if (signUpResponse.getStatusCode() != 200) {
            throw new SkipException("Could not create test user for Firestore tests: " + signUpResponse.getBody().asString());
        }

        AuthResponse authResponse = firebaseAuthClient.parseAuthResponse(signUpResponse);
        testUserToken = authResponse.getIdToken();
        testUserUid = authResponse.getLocalId();

        firestoreClient = new FirestoreClient(testUserToken);
        log.info("Firestore test setup complete - test user UID: {}", testUserUid);
    }

    @AfterClass(alwaysRun = true)
    public void cleanupFirestoreTest() {
        if (testUserToken != null) {
            try {
                // Clean up test document
                firestoreClient.deleteDocument("users", testUserUid);
                log.info("Deleted Firestore test document for UID: {}", testUserUid);
            } catch (Exception e) {
                log.warn("Failed to delete Firestore test document: {}", e.getMessage());
            }
            try {
                // Clean up test auth user
                firebaseAuthClient.deleteAccount(testUserToken);
                log.info("Deleted test user account: {}", testUserEmail);
            } catch (Exception e) {
                log.warn("Failed to delete test Firebase Auth user: {}", e.getMessage());
            }
        }
    }

    @Test
    @Story("Create user profile")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies a user profile document can be created in Firestore")
    public void testCreateUserProfileDocument() {
        Map<String, String> profileData = TestDataGenerator.buildUserProfileData(testUserUid);
        profileData.put("email", testUserEmail);

        FirestoreDocument document = firestoreClient.buildUserProfileDocument(profileData);
        Response response = firestoreClient.createDocument("users", testUserUid, document);

        ResponseValidator.assertValidFirestoreDocument(response);
        ResponseValidator.assertFieldExists(response, "fields.uid");
        ResponseValidator.assertFieldExists(response, "fields.email");
        ResponseValidator.assertFieldExists(response, "fields.displayName");

        log.info("Successfully created Firestore user profile for UID: {}", testUserUid);
    }

    @Test(dependsOnMethods = "testCreateUserProfileDocument")
    @Story("Read user profile")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies a created user profile document can be read from Firestore")
    public void testReadUserProfileDocument() {
        Response response = firestoreClient.getDocument("users", testUserUid);

        ResponseValidator.assertValidFirestoreDocument(response);
        ResponseValidator.assertFieldExists(response, "fields.uid");
        ResponseValidator.assertFieldExists(response, "fields.email");

        String storedUid = response.jsonPath().getString("fields.uid.stringValue");
        assertThat(storedUid)
                .as("Stored UID should match the test user UID")
                .isEqualTo(testUserUid);

        log.info("Successfully read Firestore user profile - UID matches: {}", testUserUid);
    }

    @Test(dependsOnMethods = "testCreateUserProfileDocument")
    @Story("Update user profile")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies specific fields of a user profile document can be updated in Firestore")
    public void testUpdateUserProfileDocument() {
        String newHealthIssues = "Diabetes, Hypertension";
        String newBloodGroup = "O+";

        Map<String, String> updateData = Map.of(
                "healthIssues", newHealthIssues,
                "bloodGroup", newBloodGroup
        );

        FirestoreDocument updateDocument = firestoreClient.buildUserProfileDocument(updateData);
        Response response = firestoreClient.updateDocument(
                "users", testUserUid, updateDocument, "healthIssues", "bloodGroup"
        );

        ResponseValidator.assertValidFirestoreDocument(response);

        // Verify the update
        Response readResponse = firestoreClient.getDocument("users", testUserUid);
        String storedHealthIssues = readResponse.jsonPath().getString("fields.healthIssues.stringValue");
        String storedBloodGroup = readResponse.jsonPath().getString("fields.bloodGroup.stringValue");

        assertThat(storedHealthIssues).isEqualTo(newHealthIssues);
        assertThat(storedBloodGroup).isEqualTo(newBloodGroup);

        log.info("Successfully updated Firestore user profile fields");
    }

    @Test
    @Story("Blood group persistence")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validates all supported blood groups can be stored and retrieved correctly from Firestore")
    public void testAllBloodGroupsPersisted() {
        String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

        for (String bloodGroup : bloodGroups) {
            String tempUid = TestDataGenerator.generateUid();
            Map<String, String> profileData = Map.of(
                    "uid", tempUid,
                    "bloodGroup", bloodGroup,
                    "displayName", "Test User"
            );

            FirestoreDocument document = firestoreClient.buildUserProfileDocument(profileData);
            Response createResponse = firestoreClient.createDocument("users", tempUid, document);
            ResponseValidator.assertStatusCode(createResponse, 200);

            Response readResponse = firestoreClient.getDocument("users", tempUid);
            String storedBloodGroup = readResponse.jsonPath().getString("fields.bloodGroup.stringValue");
            assertThat(storedBloodGroup).isEqualTo(bloodGroup);

            // Clean up
            firestoreClient.deleteDocument("users", tempUid);
            log.info("Blood group {} persisted and verified correctly", bloodGroup);
        }
    }

    @Test
    @Story("Language preference persistence")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validates user language preference is correctly persisted and retrieved")
    public void testLanguagePreferencePersisted() {
        String[] languages = {"en-US", "te-IN", "hi-IN", "ta-IN"};

        for (String language : languages) {
            String tempUid = TestDataGenerator.generateUid();
            Map<String, String> profileData = Map.of(
                    "uid", tempUid,
                    "language", language,
                    "displayName", "Lang Test User"
            );

            FirestoreDocument document = firestoreClient.buildUserProfileDocument(profileData);
            firestoreClient.createDocument("users", tempUid, document);

            Response readResponse = firestoreClient.getDocument("users", tempUid);
            String storedLanguage = readResponse.jsonPath().getString("fields.language.stringValue");
            assertThat(storedLanguage).isEqualTo(language);

            firestoreClient.deleteDocument("users", tempUid);
            log.info("Language preference {} persisted and verified correctly", language);
        }
    }

    @Test
    @Story("Document not found")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies that requesting a non-existent Firestore document returns 404")
    public void testReadNonExistentDocumentReturns404() {
        String nonExistentUid = "NON_EXISTENT_UID_" + TestDataGenerator.generateUid();

        Response response = firestoreClient.getDocument("users", nonExistentUid);

        ResponseValidator.assertStatusCode(response, 404);
        log.info("Non-existent document correctly returned 404");
    }

    @Test(dependsOnMethods = "testCreateUserProfileDocument")
    @Story("Delete user profile")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies a user profile document can be deleted from Firestore")
    public void testDeleteUserProfileDocument() {
        // Create a separate document to delete
        String tempUid = TestDataGenerator.generateUid();
        Map<String, String> profileData = TestDataGenerator.buildUserProfileData(tempUid);
        FirestoreDocument document = firestoreClient.buildUserProfileDocument(profileData);

        firestoreClient.createDocument("users", tempUid, document);

        Response deleteResponse = firestoreClient.deleteDocument("users", tempUid);
        ResponseValidator.assertStatusCode(deleteResponse, 200);

        Response readResponse = firestoreClient.getDocument("users", tempUid);
        assertThat(readResponse.getStatusCode())
                .as("Deleted document should return 404 when accessed")
                .isEqualTo(404);

        log.info("Successfully deleted Firestore document for UID: {}", tempUid);
    }

    @Test
    @Story("Emergency contact persistence")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Validates emergency contact number is correctly stored and retrieved — critical for app safety")
    public void testEmergencyContactPersisted() {
        String tempUid = TestDataGenerator.generateUid();
        String emergencyContact = TestDataGenerator.generateEmergencyContact();

        Map<String, String> profileData = Map.of(
                "uid", tempUid,
                "displayName", "Emergency Test User",
                "emergencyContact", emergencyContact
        );

        FirestoreDocument document = firestoreClient.buildUserProfileDocument(profileData);
        firestoreClient.createDocument("users", tempUid, document);

        Response readResponse = firestoreClient.getDocument("users", tempUid);
        String storedContact = readResponse.jsonPath().getString("fields.emergencyContact.stringValue");
        assertThat(storedContact)
                .as("Emergency contact should be persisted accurately")
                .isEqualTo(emergencyContact);

        firestoreClient.deleteDocument("users", tempUid);
        log.info("Emergency contact persisted correctly: {}", emergencyContact);
    }
}
