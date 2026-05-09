package com.lifeguard.clients;

import com.lifeguard.config.ConfigManager;
import com.lifeguard.models.firebase.FirestoreDocument;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

public class FirestoreClient {

    private static final Logger log = LogManager.getLogger(FirestoreClient.class);

    private final RequestSpecification requestSpec;
    private final String projectId;

    public FirestoreClient(String bearerToken) {
        this.projectId = ConfigManager.getConfig().firebaseProjectId();

        this.requestSpec = new RequestSpecBuilder()
                .setBaseUri(ConfigManager.getConfig().firestoreBaseUrl())
                .setContentType(ContentType.JSON)
                .addHeader("Authorization", "Bearer " + bearerToken)
                .addFilter(new AllureRestAssured())
                .log(LogDetail.ALL)
                .build();
    }

    /**
     * Creates or overwrites a Firestore document at the given path.
     */
    public Response createDocument(String collection, String documentId, FirestoreDocument document) {
        log.info("Creating Firestore document: {}/{}", collection, documentId);
        return RestAssured.given()
                .spec(requestSpec)
                .body(document)
                .when()
                .patch("/projects/{projectId}/databases/(default)/documents/{collection}/{documentId}",
                        projectId, collection, documentId);
    }

    /**
     * Reads a Firestore document by collection and document ID.
     */
    public Response getDocument(String collection, String documentId) {
        log.info("Reading Firestore document: {}/{}", collection, documentId);
        return RestAssured.given()
                .spec(requestSpec)
                .when()
                .get("/projects/{projectId}/databases/(default)/documents/{collection}/{documentId}",
                        projectId, collection, documentId);
    }

    /**
     * Updates specific fields of a Firestore document.
     */
    public Response updateDocument(String collection, String documentId,
                                   FirestoreDocument document, String... updateMask) {
        log.info("Updating Firestore document: {}/{}", collection, documentId);
        RequestSpecification spec = RestAssured.given().spec(requestSpec).body(document);
        for (String field : updateMask) {
            spec = spec.queryParam("updateMask.fieldPaths", field);
        }
        return spec.when()
                .patch("/projects/{projectId}/databases/(default)/documents/{collection}/{documentId}",
                        projectId, collection, documentId);
    }

    /**
     * Deletes a Firestore document.
     */
    public Response deleteDocument(String collection, String documentId) {
        log.info("Deleting Firestore document: {}/{}", collection, documentId);
        return RestAssured.given()
                .spec(requestSpec)
                .when()
                .delete("/projects/{projectId}/databases/(default)/documents/{collection}/{documentId}",
                        projectId, collection, documentId);
    }

    /**
     * Lists documents in a Firestore collection.
     */
    public Response listDocuments(String collection) {
        log.info("Listing documents in collection: {}", collection);
        return RestAssured.given()
                .spec(requestSpec)
                .when()
                .get("/projects/{projectId}/databases/(default)/documents/{collection}",
                        projectId, collection);
    }

    /**
     * Builds a Firestore document from a UserProfile map.
     */
    public FirestoreDocument buildUserProfileDocument(Map<String, String> profileData) {
        Map<String, FirestoreDocument.FieldValue> fields = new HashMap<>();
        profileData.forEach((key, value) ->
                fields.put(key, FirestoreDocument.FieldValue.ofString(value))
        );
        return FirestoreDocument.builder().fields(fields).build();
    }

    /**
     * Parses a Response into a FirestoreDocument object.
     */
    public FirestoreDocument parseDocument(Response response) {
        return response.then().extract().as(FirestoreDocument.class);
    }
}
