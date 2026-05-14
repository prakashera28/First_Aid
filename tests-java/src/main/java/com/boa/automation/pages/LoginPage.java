package com.boa.automation.pages;

import com.microsoft.playwright.*;
import com.boa.automation.utils.ConfigManager;


public class LoginPage extends BasePage {

    // --- URL constants ---
    public static final String BASE_URL  = ConfigManager.getBaseUrl();
    public static final String LOGIN_URL = ConfigManager.getLoginUrl();

    // --- Locators ---
    private final Locator signInButton;
    private final Locator userIdInput;
    private final Locator passwordInput;
    private final Locator submitButton;
    private final Locator rememberMeCheckbox;
    private final Locator forgotIdLink;
    private final Locator forgotPasswordLink;
    private final Locator errorMessage;
    private final Locator enrollNowLink;
    private final Locator showPasswordToggle;
    private final Locator cancelButton;

    public LoginPage(Page page) {
        super(page);

        signInButton = page.locator(
            "#header-signin-btn, [aria-label*='Sign In'], .sign-in-btn, #signIn"
        );
        userIdInput = page.locator(
            "#onlineId1, [name='onlineId'], #userId, input[aria-label*='User ID'], input[placeholder*='User ID']"
        );
        passwordInput = page.locator(
            "#tlpvt, [name='passcode'], #password, input[type='password'], input[aria-label*='Password']"
        );
        submitButton = page.locator(
            "#btn-login, #signInBtn, button[type='submit'], [aria-label*='Sign In'], .btn-login"
        );
        rememberMeCheckbox = page.locator(
            "#rememberIdCheckbox, [name='rememberMe'], [aria-label*='Remember']"
        );
        forgotIdLink = page.locator(
            "#forgotId, a:has-text('Forgot ID'), a[href*='forgotId']"
        );
        forgotPasswordLink = page.locator(
            "#forgotPassword, a:has-text('Forgot Password'), a[href*='forgotPassword']"
        );
        errorMessage = page.locator(
            ".error-msg, [role='alert'], .login-error, #loginError, [aria-live='assertive']"
        );
        enrollNowLink = page.locator(
            "a:has-text('Enroll Now'), a:has-text('Enroll'), #enrollNow"
        );
        showPasswordToggle = page.locator(
            "[aria-label*='Show password'], .show-password, #showPwd"
        );
        cancelButton = page.locator(
            "button:has-text('Cancel'), #cancelBtn"
        );
    }

    // --- Navigation ---
    public void goToLoginPage() {
        navigate(LOGIN_URL);
        waitForPageLoad();
    }

    public void goToHomePage() {
        navigate(BASE_URL);
        waitForPageLoad();
    }

    // --- Actions ---
    public void clickSignInButton() {
        signInButton.first().click();
        page.waitForTimeout(1000);
    }

    public void enterUserId(String userId) {
        userIdInput.first().clear();
        userIdInput.first().fill(userId);
    }

    public void enterPassword(String password) {
        passwordInput.first().clear();
        passwordInput.first().fill(password);
    }

    public void clickSubmit() {
        submitButton.first().click();
    }

    public void checkRememberMe() {
        if (!rememberMeCheckbox.isChecked()) {
            rememberMeCheckbox.check();
        }
    }

    public void uncheckRememberMe() {
        if (rememberMeCheckbox.isChecked()) {
            rememberMeCheckbox.uncheck();
        }
    }

    public void clickForgotId() {
        forgotIdLink.first().click();
        waitForPageLoad();
    }

    public void clickForgotPassword() {
        forgotPasswordLink.first().click();
        waitForPageLoad();
    }

    public void clickEnrollNow() {
        enrollNowLink.first().click();
        waitForPageLoad();
    }

    public void toggleShowPassword() {
        showPasswordToggle.first().click();
    }

    public void clickCancel() {
        cancelButton.first().click();
    }

    // --- Composite actions ---
    public void login(String userId, String password) {
        enterUserId(userId);
        enterPassword(password);
        clickSubmit();
    }

    public void loginFromHomePage(String userId, String password) {
        goToHomePage();
        clickSignInButton();
        login(userId, password);
    }

    // --- Getters for raw locators (used in test assertions) ---
    public Locator getUserIdInput()        { return userIdInput; }
    public Locator getPasswordInput()      { return passwordInput; }
    public Locator getSubmitButton()       { return submitButton; }
    public Locator getRememberMeCheckbox() { return rememberMeCheckbox; }
    public Locator getForgotIdLink()       { return forgotIdLink; }
    public Locator getForgotPasswordLink() { return forgotPasswordLink; }
    public Locator getErrorMessage()       { return errorMessage; }
    public Locator getEnrollNowLink()      { return enrollNowLink; }
    public Locator getShowPasswordToggle() { return showPasswordToggle; }
    public Locator getSignInButton()       { return signInButton; }

    // --- Assertions ---
    public void assertLoginFormDisplayed() {
        assertVisible(userIdInput.first(),   "User ID field");
        assertVisible(passwordInput.first(), "Password field");
        assertVisible(submitButton.first(),  "Submit button");
    }

    public void assertErrorMessageVisible() {
        if (!errorMessage.first().isVisible())
            throw new AssertionError("Error message should be visible");
    }

    public void assertErrorContains(String text) {
        String actual = errorMessage.first().innerText();
        if (!actual.toLowerCase().contains(text.toLowerCase()))
            throw new AssertionError("Error message should contain '" + text + "' but was: " + actual);
    }

    public void assertRememberMeChecked() {
        if (!rememberMeCheckbox.isChecked())
            throw new AssertionError("Remember Me should be checked");
    }

    public void assertRememberMeUnchecked() {
        if (rememberMeCheckbox.isChecked())
            throw new AssertionError("Remember Me should be unchecked");
    }

    public void assertPasswordMasked() {
        String type = passwordInput.first().getAttribute("type");
        if (!"password".equals(type))
            throw new AssertionError("Password field should be type 'password' but was: " + type);
    }

    public void assertPasswordVisible() {
        String type = passwordInput.first().getAttribute("type");
        if (!"text".equals(type))
            throw new AssertionError("Password field should be type 'text' when revealed but was: " + type);
    }

    public void assertUserIdValue(String expected) {
        String actual = userIdInput.first().inputValue();
        if (!expected.equals(actual))
            throw new AssertionError("Expected User ID value '" + expected + "' but was: " + actual);
    }

    public void assertPageLoaded() {
        assertTitle("Bank of America");
    }

    public String getErrorMessageText() {
        return errorMessage.first().innerText();
    }
}
