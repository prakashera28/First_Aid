export const TEST_USERS = {
  validUser: {
    userId: process.env.BOA_USER_ID || "testUser123",
    password: process.env.BOA_PASSWORD || "TestPass@123",
  },
  invalidUser: {
    userId: "invalidUser999",
    password: "WrongPassword123",
  },
  emptyUser: {
    userId: "",
    password: "",
  },
  userIdOnly: {
    userId: "someUserId",
    password: "",
  },
  passwordOnly: {
    userId: "",
    password: "somePassword",
  },
  sqlInjection: {
    userId: "' OR '1'='1",
    password: "' OR '1'='1",
  },
  xssAttempt: {
    userId: "<script>alert('xss')</script>",
    password: "<script>alert('xss')</script>",
  },
  specialCharacters: {
    userId: "user!@#$%^&*()",
    password: "pass!@#$%^&*()",
  },
  longUserId: {
    userId: "a".repeat(256),
    password: "password",
  },
};

export const EXPECTED_MESSAGES = {
  emptyFieldError: /Please enter/i,
  invalidCredentials: /incorrect|invalid|not found|does not match/i,
  accountLocked: /locked|suspended|blocked/i,
  sessionExpired: /session.*expired|timed out/i,
};

export const URLS = {
  homePage: "https://www.bankofamerica.com",
  loginPage: "https://secure.bankofamerica.com/login/sign-in/signIn.go",
  forgotId: "https://secure.bankofamerica.com/login/sign-in/forgotId.go",
  forgotPassword:
    "https://secure.bankofamerica.com/login/sign-in/forgotPassword.go",
  enroll: "https://secure.bankofamerica.com/login/sign-in/enrollment.go",
};
