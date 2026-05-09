package com.lifeguard.firebase;

import com.lifeguard.BaseTest;
import com.lifeguard.models.firebase.AuthResponse;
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

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Epic("LifeGuard AI")
@Feature("Firebase Authentication API")
public class FirebaseAuthTest extends BaseTest {

    private final List<String> createdUserTokens = new ArrayList<>();

    @BeforeClass
    public void checkConfiguration() {
        if (!isFirebaseConfigured()) {
            throw new SkipException("Firebase API key not configured. Set 'firebase.api.key' in config.properties.");
        }
    }

    @AfterClass(alwaysRun = true)
    public void cleanupCreatedUsers() {
        log.info("Cleaning up {} test users created during test run", createdUserTokens.size());
        createdUserTokens.forEach(token -> {
            try {
                firebaseAuthClient.deleteAccount(token);
                log.info("Deleted test user with token prefix: {}...", token.substring(0, Math.min(20, token.length())));
            } catch (Exception e) {
                log.warn("Failed to delete test user: {}", e.getMessage());
            }
        });
    }

    @Test
    @Story("User registration")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies a new user can successfully register via the Firebase Auth API")
    public void testSuccessfulUserSignUp() {
        String email = TestDataGenerator.generateEmail();
        String password = TestDataGenerator.generatePassword();

        Response response = firebaseAuthClient.signUp(email, password);

        ResponseValidator.assertValidAuthResponse(response);
        ResponseValidator.assertFieldEquals(response, "email", email);
        ResponseValidator.assertResponseTime(response, 10000);

        AuthResponse authResponse = firebaseAuthClient.parseAuthResponse(response);
        assertThat(authResponse.getLocalId()).isNotBlank();
        assertThat(authResponse.getIdToken()).isNotBlank();
        assertThat(authResponse.getEmail()).isEqualTo(email);

        createdUserTokens.add(authResponse.getIdToken());
        log.info("Successfully registered user: {} with UID: {}", email, authResponse.getLocalId());
    }

    @Test
    @Story("User login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verifies an existing user can sign in and receive a valid ID token")
    public void testSuccessfulUserSignIn() {
        // First register a user
        String email = TestDataGenerator.generateEmail();
        String password = TestDataGenerator.generatePassword();
        Response signUpResponse = firebaseAuthClient.signUp(email, password);
        ResponseValidator.assertStatusCode(signUpResponse, 200);
        AuthResponse signUpAuth = firebaseAuthClient.parseAuthResponse(signUpResponse);
        createdUserTokens.add(signUpAuth.getIdToken());

        // Now sign in
        Response signInResponse = firebaseAuthClient.signIn(email, password);

        ResponseValidator.assertValidAuthResponse(signInResponse);
        ResponseValidator.assertFieldEquals(signInResponse, "email", email);

        AuthResponse signInAuth = firebaseAuthClient.parseAuthResponse(signInResponse);
        assertThat(signInAuth.getLocalId()).isEqualTo(signUpAuth.getLocalId());
        assertThat(signInAuth.getIdToken()).isNotBlank();
        assertThat(signInAuth.isRegistered()).isTrue();

        log.info("Successfully signed in user: {}", email);
    }

    @Test
    @Story("Token validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies the ID token obtained from sign-in can be used to fetch user info")
    public void testGetUserInfoWithValidToken() {
        String email = TestDataGenerator.generateEmail();
        String password = TestDataGenerator.generatePassword();

        Response signUpResponse = firebaseAuthClient.signUp(email, password);
        AuthResponse authResponse = firebaseAuthClient.parseAuthResponse(signUpResponse);
        createdUserTokens.add(authResponse.getIdToken());

        Response userInfoResponse = firebaseAuthClient.getUserInfo(authResponse.getIdToken());

        ResponseValidator.assertStatusCode(userInfoResponse, 200);
        ResponseValidator.assertFieldExists(userInfoResponse, "users");
        ResponseValidator.assertFieldExists(userInfoResponse, "users[0].localId");
        ResponseValidator.assertFieldEquals(userInfoResponse, "users[0].email", email);

        log.info("Successfully fetched user info for: {}", email);
    }

    @Test
    @Story("Profile update")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verifies a user can update their display name via the Firebase Auth API")
    public void testUpdateUserDisplayName() {
        String email = TestDataGenerator.generateEmail();
        String password = TestDataGenerator.generatePassword();
        String newDisplayName = TestDataGenerator.generateDisplayName();

        Response signUpResponse = firebaseAuthClient.signUp(email, password);
        AuthResponse authResponse = firebaseAuthClient.parseAuthResponse(signUpResponse);
        createdUserTokens.add(authResponse.getIdToken());

        Response updateResponse = firebaseAuthClient.updateProfile(authResponse.getIdToken(), newDisplayName);

        ResponseValidator.assertStatusCode(updateResponse, 200);
        ResponseValidator.assertFieldExists(updateResponse, "idToken");

        AuthResponse updatedAuth = firebaseAuthClient.parseAuthResponse(updateResponse);
        assertThat(updatedAuth.getDisplayName()).isEqualTo(newDisplayName);

        log.info("Successfully updated display name to: {}", newDisplayName);
    }

    @Test
    @Story("Password reset")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies the password reset email endpoint works for a registered user")
    public void testPasswordResetEmail() {
        String email = TestDataGenerator.generateEmail();
        String password = TestDataGenerator.generatePassword();

        Response signUpResponse = firebaseAuthClient.signUp(email, password);
        AuthResponse authResponse = firebaseAuthClient.parseAuthResponse(signUpResponse);
        createdUserTokens.add(authResponse.getIdToken());

        Response resetResponse = firebaseAuthClient.sendPasswordReset(email);

        ResponseValidator.assertStatusCode(resetResponse, 200);
        ResponseValidator.assertFieldEquals(resetResponse, "email", email);

        log.info("Password reset email triggered for: {}", email);
    }

    @Test
    @Story("Error handling")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies signing in with wrong credentials returns a 400 error")
    public void testSignInWithWrongPasswordReturns400() {
        String email = TestDataGenerator.generateEmail();
        String correctPassword = TestDataGenerator.generatePassword();

        Response signUpResponse = firebaseAuthClient.signUp(email, correctPassword);
        AuthResponse authResponse = firebaseAuthClient.parseAuthResponse(signUpResponse);
        createdUserTokens.add(authResponse.getIdToken());

        Response signInResponse = firebaseAuthClient.signIn(email, "WrongPassword123!");

        ResponseValidator.assertStatusCode(signInResponse, 400);
        ResponseValidator.assertFieldExists(signInResponse, "error");
        ResponseValidator.assertFieldExists(signInResponse, "error.message");

        String errorMessage = signInResponse.jsonPath().getString("error.message");
        assertThat(errorMessage)
                .as("Error message should indicate invalid credentials")
                .containsIgnoringCase("INVALID");

        log.info("Incorrect password correctly returned error: {}", errorMessage);
    }

    @Test
    @Story("Error handling")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verifies registering with a duplicate email returns a 400 error")
    public void testDuplicateEmailRegistrationReturns400() {
        String email = TestDataGenerator.generateEmail();
        String password = TestDataGenerator.generatePassword();

        Response firstSignUp = firebaseAuthClient.signUp(email, password);
        ResponseValidator.assertStatusCode(firstSignUp, 200);
        createdUserTokens.add(firebaseAuthClient.parseAuthResponse(firstSignUp).getIdToken());

        Response secondSignUp = firebaseAuthClient.signUp(email, password);

        ResponseValidator.assertStatusCode(secondSignUp, 400);
        String errorMessage = secondSignUp.jsonPath().getString("error.message");
        assertThat(errorMessage)
                .as("Duplicate email should return EMAIL_EXISTS error")
                .containsIgnoringCase("EMAIL_EXISTS");

        log.info("Duplicate email correctly returned error: {}", errorMessage);
    }

    @Test
    @Story("Error handling")
    @Severity(SeverityLevel.MINOR)
    @Description("Verifies that a short password (less than 6 chars) is rejected by Firebase")
    public void testWeakPasswordReturns400() {
        String email = TestDataGenerator.generateEmail();
        String weakPassword = "123";

        Response response = firebaseAuthClient.signUp(email, weakPassword);

        ResponseValidator.assertStatusCode(response, 400);
        String errorMessage = response.jsonPath().getString("error.message");
        assertThat(errorMessage)
                .as("Weak password should trigger WEAK_PASSWORD error")
                .containsIgnoringCase("WEAK_PASSWORD");

        log.info("Weak password correctly rejected: {}", errorMessage);
    }

    @Test
    @Story("Error handling")
    @Severity(SeverityLevel.MINOR)
    @Description("Verifies that an invalid email format is rejected by Firebase Auth")
    public void testInvalidEmailFormatReturns400() {
        String invalidEmail = "not-an-email";
        String password = TestDataGenerator.generatePassword();

        Response response = firebaseAuthClient.signUp(invalidEmail, password);

        ResponseValidator.assertStatusCode(response, 400);
        String errorMessage = response.jsonPath().getString("error.message");
        assertThat(errorMessage)
                .as("Invalid email format should return an error")
                .isNotBlank();

        log.info("Invalid email format correctly rejected: {}", errorMessage);
    }

    @Test
    @Story("Token expiry")
    @Severity(SeverityLevel.MINOR)
    @Description("Verifies that an invalid/expired token returns a 400 error when used in getUserInfo")
    public void testInvalidTokenReturns400() {
        String fakeToken = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9.fake.signature";

        Response response = firebaseAuthClient.getUserInfo(fakeToken);

        assertThat(response.getStatusCode())
                .as("Invalid token should return 400")
                .isEqualTo(400);
        log.info("Invalid token correctly returned status: {}", response.getStatusCode());
    }
}
