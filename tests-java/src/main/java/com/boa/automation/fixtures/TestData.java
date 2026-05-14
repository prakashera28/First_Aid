package com.boa.automation.fixtures;

import com.boa.automation.utils.ConfigManager;

public final class TestData {

    private TestData() {}

    // --- Credential sets ---
    public static final String VALID_USER_ID   = ConfigManager.getBoaUserId();
    public static final String VALID_PASSWORD  = ConfigManager.getBoaPassword();

    public static final String INVALID_USER_ID  = "invalidUser999";
    public static final String INVALID_PASSWORD = "WrongPassword123";

    public static final String EMPTY = "";

    public static final String SQL_INJECTION   = "' OR '1'='1";
    public static final String XSS_PAYLOAD     = "<script>alert('xss')</script>";
    public static final String LONG_USER_ID    = new String(new char[256]).replace('\0', 'a');
    public static final String SPECIAL_CHARS   = "user!@#$%^&*()";

    // --- Expected error patterns ---
    public static final String ERROR_INVALID_CREDENTIALS = "incorrect|invalid|not found|does not match";
    public static final String ERROR_EMPTY_FIELD         = "please enter|required";
    public static final String ERROR_ACCOUNT_LOCKED      = "locked|suspended|blocked";

    // --- URLs ---
    public static final String HOME_URL          = "https://www.bankofamerica.com";
    public static final String LOGIN_URL         = "https://secure.bankofamerica.com/login/sign-in/signIn.go";
    public static final String FORGOT_ID_URL     = "https://secure.bankofamerica.com/login/sign-in/forgotId.go";
    public static final String FORGOT_PASS_URL   = "https://secure.bankofamerica.com/login/sign-in/forgotPassword.go";
    public static final String ENROLL_URL        = "https://secure.bankofamerica.com/login/sign-in/enrollment.go";

    // --- TestNG DataProvider data ---
    public static Object[][] invalidCredentialPairs() {
        return new Object[][] {
            { INVALID_USER_ID, INVALID_PASSWORD },
            { EMPTY,           EMPTY            },
            { INVALID_USER_ID, EMPTY            },
            { EMPTY,           INVALID_PASSWORD },
        };
    }

    public static Object[][] securityInputPairs() {
        return new Object[][] {
            { SQL_INJECTION, SQL_INJECTION },
            { XSS_PAYLOAD,  XSS_PAYLOAD   },
            { LONG_USER_ID, "password"    },
            { SPECIAL_CHARS, SPECIAL_CHARS },
        };
    }
}
