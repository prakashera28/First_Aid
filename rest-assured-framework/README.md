# LifeGuard AI — Rest Assured Automation Framework

Java-based API test automation framework for the **LifeGuard AI** emergency first aid application. Tests cover the two external APIs the app depends on: **Google Gemini AI** and **Firebase** (Authentication + Firestore).

---

## Framework Architecture

```
rest-assured-framework/
├── pom.xml                          # Maven build + dependencies
└── src/
    ├── main/java/com/lifeguard/
    │   ├── config/
    │   │   ├── ApiConfig.java       # Owner-based type-safe config interface
    │   │   └── ConfigManager.java   # Singleton config accessor
    │   ├── models/
    │   │   ├── UserProfile.java
    │   │   ├── ChatMessage.java
    │   │   ├── HospitalLocation.java
    │   │   ├── GroundingSource.java
    │   │   ├── gemini/
    │   │   │   ├── GeminiRequest.java
    │   │   │   └── GeminiResponse.java
    │   │   └── firebase/
    │   │       ├── SignUpRequest.java
    │   │       ├── SignInRequest.java
    │   │       ├── AuthResponse.java
    │   │       └── FirestoreDocument.java
    │   ├── clients/
    │   │   ├── GeminiApiClient.java      # Gemini REST API client
    │   │   ├── FirebaseAuthClient.java   # Firebase Auth REST API client
    │   │   └── FirestoreClient.java      # Firestore REST API client
    │   └── utils/
    │       ├── TestDataGenerator.java    # Faker-based test data
    │       └── ResponseValidator.java   # Common assertion helpers
    └── test/
        ├── java/com/lifeguard/
        │   ├── BaseTest.java                          # Suite setup, client init
        │   ├── gemini/
        │   │   ├── GeminiFirstAidChatTest.java        # 9 chat API tests
        │   │   └── GeminiNearbyPlacesTest.java        # 5 map search tests
        │   ├── firebase/
        │   │   ├── FirebaseAuthTest.java               # 9 auth tests
        │   │   └── FirebaseFirestoreTest.java          # 8 Firestore CRUD tests
        │   └── integration/
        │       └── EndToEndTest.java                   # 5 E2E journey tests
        └── resources/
            ├── testng.xml                   # TestNG suite definition
            ├── config.properties            # API configuration (template)
            ├── log4j2.xml                   # Logging config
            └── test-data/
                ├── chat-messages.json       # Sample first aid queries
                └── user-profiles.json       # Sample user profiles
```

---

## Technology Stack

| Tool | Version | Purpose |
|------|---------|---------|
| Java | 11+ | Language |
| Maven | 3.8+ | Build & dependency management |
| Rest Assured | 5.4.0 | HTTP API testing |
| TestNG | 7.9.0 | Test framework & execution |
| Allure | 2.27.0 | Test reporting |
| Jackson | 2.17.1 | JSON serialization/deserialization |
| Lombok | 1.18.32 | Boilerplate reduction |
| AssertJ | 3.26.0 | Fluent assertions |
| Owner | 1.0.12 | Type-safe configuration |
| JavaFaker | 1.0.2 | Test data generation |
| Log4j2 | 2.23.1 | Logging |

---

## APIs Under Test

### 1. Google Gemini AI API
- **Base URL**: `https://generativelanguage.googleapis.com/v1beta`
- **Model**: `gemini-2.5-flash`
- **Tests cover**:
  - Single-turn first aid queries
  - Multi-turn conversations
  - System instruction (LifeGuard AI persona)
  - Google Search grounding
  - Multi-language responses (English, Hindi, Telugu, Tamil)
  - Nearby hospital/pharmacy search
  - Error handling (invalid API key, empty request)

### 2. Firebase Authentication REST API
- **Base URL**: `https://identitytoolkit.googleapis.com/v1`
- **Tests cover**:
  - User sign-up (`/accounts:signUp`)
  - User sign-in (`/accounts:signInWithPassword`)
  - Fetch user info (`/accounts:lookup`)
  - Update profile (`/accounts:update`)
  - Password reset (`/accounts:sendOobCode`)
  - Account deletion (`/accounts:delete`)
  - Error cases: duplicate email, wrong password, weak password, invalid email

### 3. Firebase Firestore REST API
- **Base URL**: `https://firestore.googleapis.com/v1`
- **Tests cover**:
  - Create user profile document
  - Read user profile document
  - Update specific fields (blood group, language, emergency contact)
  - Delete document
  - 404 for non-existent documents
  - All blood group values
  - All supported languages

---

## Setup & Configuration

### Prerequisites
- Java 11+
- Maven 3.8+

### Step 1 — Clone and navigate
```bash
cd rest-assured-framework
```

### Step 2 — Configure API keys

Set the following environment variables (recommended) or update `config.properties`:

```bash
export GEMINI_API_KEY="your-gemini-api-key"
export FIREBASE_API_KEY="your-firebase-web-api-key"
export FIREBASE_PROJECT_ID="your-firebase-project-id"
```

**Where to get these:**
- **Gemini API key**: [Google AI Studio](https://aistudio.google.com/app/apikey)
- **Firebase API key**: Firebase Console → Project Settings → General → Web API Key
- **Firebase Project ID**: Firebase Console → Project Settings → General → Project ID

### Step 3 — Run all tests
```bash
mvn clean test
```

### Step 4 — Generate Allure report
```bash
mvn allure:serve
```

---

## Running Specific Test Suites

```bash
# Run only Gemini tests
mvn test -Dgroups="gemini"

# Run only Firebase Auth tests
mvn test -Dtest="FirebaseAuthTest"

# Run only Firestore tests
mvn test -Dtest="FirebaseFirestoreTest"

# Run only end-to-end tests
mvn test -Dtest="EndToEndTest"

# Run with a custom Gemini model
mvn test -Dgemini.model=gemini-2.0-flash
```

---

## Test Behaviour Without API Keys

All test classes include a `@BeforeClass` check that gracefully **skips** the test suite if the required API keys are not configured. This means you can run `mvn test` without any credentials and the build will pass (with skipped tests reported).

---

## Test Data

- **User profiles**: Generated dynamically using JavaFaker (unique emails, names, phone numbers)
- **Test cleanup**: All created Firebase users and Firestore documents are deleted in `@AfterClass` methods
- **Static samples**: `src/test/resources/test-data/` contains JSON fixtures for reference

---

## CI/CD Integration

Add to your CI pipeline (GitHub Actions example):

```yaml
- name: Run API Tests
  env:
    GEMINI_API_KEY: ${{ secrets.GEMINI_API_KEY }}
    FIREBASE_API_KEY: ${{ secrets.FIREBASE_API_KEY }}
    FIREBASE_PROJECT_ID: ${{ secrets.FIREBASE_PROJECT_ID }}
  run: |
    cd rest-assured-framework
    mvn clean test
```
