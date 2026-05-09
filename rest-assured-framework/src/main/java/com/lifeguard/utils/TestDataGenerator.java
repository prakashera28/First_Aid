package com.lifeguard.utils;

import com.github.javafaker.Faker;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TestDataGenerator {

    private static final Faker faker = new Faker();

    private static final List<String> BLOOD_GROUPS = Arrays.asList(
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    );

    private static final List<String> LANGUAGES = Arrays.asList(
            "en-US", "te-IN", "hi-IN", "ta-IN"
    );

    private static final List<String> FIRST_AID_QUERIES = Arrays.asList(
            "How do I perform CPR on an adult?",
            "What should I do if someone is choking?",
            "How to treat a burn injury?",
            "What are the signs of a heart attack?",
            "How to treat heat stroke?",
            "What to do if someone is bleeding heavily?",
            "How to perform the Heimlich maneuver?",
            "What are the signs of a stroke?",
            "How to treat an allergic reaction?",
            "What to do if someone has a seizure?"
    );

    private TestDataGenerator() {}

    /**
     * Generates a unique email address for testing.
     */
    public static String generateEmail() {
        return "test_" + UUID.randomUUID().toString().substring(0, 8) + "@lifeguard-test.com";
    }

    /**
     * Generates a valid test password (min 6 chars per Firebase requirements).
     */
    public static String generatePassword() {
        return "Test@" + faker.internet().password(8, 12, true, true);
    }

    /**
     * Generates a full name.
     */
    public static String generateDisplayName() {
        return faker.name().fullName();
    }

    /**
     * Generates an Indian mobile number format.
     */
    public static String generateMobileNumber() {
        return "9" + faker.number().digits(9);
    }

    /**
     * Generates an emergency contact number.
     */
    public static String generateEmergencyContact() {
        return "9" + faker.number().digits(9);
    }

    /**
     * Returns a random blood group.
     */
    public static String randomBloodGroup() {
        return BLOOD_GROUPS.get(faker.random().nextInt(BLOOD_GROUPS.size()));
    }

    /**
     * Returns a random supported language code.
     */
    public static String randomLanguage() {
        return LANGUAGES.get(faker.random().nextInt(LANGUAGES.size()));
    }

    /**
     * Returns a random first aid query for testing the chat API.
     */
    public static String randomFirstAidQuery() {
        return FIRST_AID_QUERIES.get(faker.random().nextInt(FIRST_AID_QUERIES.size()));
    }

    /**
     * Builds a complete user profile data map for Firestore document creation.
     */
    public static Map<String, String> buildUserProfileData(String uid) {
        Map<String, String> profile = new HashMap<>();
        profile.put("uid", uid);
        profile.put("displayName", generateDisplayName());
        profile.put("email", generateEmail());
        profile.put("mobile", generateMobileNumber());
        profile.put("emergencyContact", generateEmergencyContact());
        profile.put("bloodGroup", randomBloodGroup());
        profile.put("healthIssues", faker.medical().diseaseName());
        profile.put("language", "en-US");
        return profile;
    }

    /**
     * Generates coordinates near Hyderabad, India (where the app is likely used).
     */
    public static double[] generateHyderabadCoordinates() {
        double baseLat = 17.3850;
        double baseLon = 78.4867;
        double offset = faker.random().nextDouble() * 0.05;
        return new double[]{baseLat + offset, baseLon + offset};
    }

    /**
     * Generates a random UID.
     */
    public static String generateUid() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
