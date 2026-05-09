package com.lifeguard.clients;

import com.lifeguard.config.ConfigManager;
import com.lifeguard.models.firebase.AuthResponse;
import com.lifeguard.models.firebase.SignInRequest;
import com.lifeguard.models.firebase.SignUpRequest;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FirebaseAuthClient {

    private static final Logger log = LogManager.getLogger(FirebaseAuthClient.class);

    private final RequestSpecification requestSpec;
    private final String apiKey;

    public FirebaseAuthClient() {
        this.apiKey = ConfigManager.getConfig().firebaseApiKey();

        this.requestSpec = new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getConfig().firebaseBaseUrl())
                .setContentType(ContentType.JSON)
                .addQueryParam("key", apiKey)
                .addFilter(new AllureRestAssured())
                .log(LogDetail.ALL)
                .build();
    }

    /**
     * Signs up a new user with email and password.
     */
    public Response signUp(String email, String password) {
        log.info("Signing up new user with email: {}", email);
        SignUpRequest request = SignUpRequest.builder()
                .email(email)
                .password(password)
                .returnSecureToken(true)
                .build();
        return RestAssured.given()
                .spec(requestSpec)
                .body(request)
                .when()
                .post("/accounts:signUp");
    }

    /**
     * Signs in an existing user with email and password.
     */
    public Response signIn(String email, String password) {
        log.info("Signing in user with email: {}", email);
        SignInRequest request = SignInRequest.builder()
                .email(email)
                .password(password)
                .returnSecureToken(true)
                .build();
        return RestAssured.given()
                .spec(requestSpec)
                .body(request)
                .when()
                .post("/accounts:signInWithPassword");
    }

    /**
     * Gets user account information using an ID token.
     */
    public Response getUserInfo(String idToken) {
        log.info("Fetching user info for token starting with: {}...", idToken.substring(0, Math.min(20, idToken.length())));
        return RestAssured.given()
                .spec(requestSpec)
                .body("{\"idToken\":\"" + idToken + "\"}")
                .when()
                .post("/accounts:lookup");
    }

    /**
     * Sends a password reset email to the given address.
     */
    public Response sendPasswordReset(String email) {
        log.info("Sending password reset email to: {}", email);
        String body = String.format("{\"requestType\":\"PASSWORD_RESET\",\"email\":\"%s\"}", email);
        return RestAssured.given()
                .spec(requestSpec)
                .body(body)
                .when()
                .post("/accounts:sendOobCode");
    }

    /**
     * Updates user display name using an ID token.
     */
    public Response updateProfile(String idToken, String displayName) {
        log.info("Updating profile display name to: {}", displayName);
        String body = String.format(
                "{\"idToken\":\"%s\",\"displayName\":\"%s\",\"returnSecureToken\":true}",
                idToken, displayName
        );
        return RestAssured.given()
                .spec(requestSpec)
                .body(body)
                .when()
                .post("/accounts:update");
    }

    /**
     * Deletes a user account using an ID token.
     */
    public Response deleteAccount(String idToken) {
        log.info("Deleting user account");
        String body = String.format("{\"idToken\":\"%s\"}", idToken);
        return RestAssured.given()
                .spec(requestSpec)
                .body(body)
                .when()
                .post("/accounts:delete");
    }

    /**
     * Parses a Response into an AuthResponse object.
     */
    public AuthResponse parseAuthResponse(Response response) {
        return response.then().extract().as(AuthResponse.class);
    }
}
