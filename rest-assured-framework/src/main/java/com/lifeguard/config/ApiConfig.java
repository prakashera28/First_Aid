package com.lifeguard.config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.Config.LoadPolicy;
import org.aeonbits.owner.Config.LoadType;
import org.aeonbits.owner.Config.Sources;

@LoadPolicy(LoadType.MERGE)
@Sources({
    "system:properties",
    "system:env",
    "classpath:config.properties"
})
public interface ApiConfig extends Config {

    @Key("gemini.base.url")
    @DefaultValue("https://generativelanguage.googleapis.com/v1beta")
    String geminiBaseUrl();

    @Key("gemini.api.key")
    @DefaultValue("")
    String geminiApiKey();

    @Key("gemini.model")
    @DefaultValue("gemini-2.5-flash")
    String geminiModel();

    @Key("gemini.timeout.seconds")
    @DefaultValue("60")
    int geminiTimeoutSeconds();

    @Key("firebase.base.url")
    @DefaultValue("https://identitytoolkit.googleapis.com/v1")
    String firebaseBaseUrl();

    @Key("firebase.api.key")
    @DefaultValue("")
    String firebaseApiKey();

    @Key("firebase.project.id")
    @DefaultValue("")
    String firebaseProjectId();

    @Key("firestore.base.url")
    @DefaultValue("https://firestore.googleapis.com/v1")
    String firestoreBaseUrl();

    @Key("firestore.timeout.seconds")
    @DefaultValue("30")
    int firestoreTimeoutSeconds();

    @Key("test.env")
    @DefaultValue("dev")
    String testEnvironment();

    @Key("test.retry.count")
    @DefaultValue("2")
    int retryCount();
}
