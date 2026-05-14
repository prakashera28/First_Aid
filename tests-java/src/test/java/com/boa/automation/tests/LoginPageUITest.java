package com.boa.automation.tests;

import com.boa.automation.base.BaseTest;
import com.boa.automation.pages.LoginPage;
import com.boa.automation.utils.PageHelpers;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

@Epic("Bank of America Login")
@Feature("Login Page - UI & Form Elements")
public class LoginPageUITest extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void openLoginPage() {
        loginPage = new LoginPage(page);
        loginPage.goToLoginPage();
        PageHelpers.dismissCookieBanner(page);
        PageHelpers.dismissModal(page);
    }

    @Test(description = "Login page loads with correct title")
    @Story("Page Load")
    @Severity(SeverityLevel.CRITICAL)
    public void testPageLoadsSuccessfully() {
        loginPage.assertPageLoaded();
        assertTrue(page.url().contains("bankofamerica.com"),
                "URL should contain 'bankofamerica.com'");
    }

    @Test(description = "User ID input field is visible")
    @Story("UI Elements")
    @Severity(SeverityLevel.CRITICAL)
    public void testUserIdFieldVisible() {
        assertTrue(loginPage.getUserIdInput().first().isVisible(),
                "User ID field should be visible");
    }

    @Test(description = "Password input field is visible")
    @Story("UI Elements")
    @Severity(SeverityLevel.CRITICAL)
    public void testPasswordFieldVisible() {
        assertTrue(loginPage.getPasswordInput().first().isVisible(),
                "Password field should be visible");
    }

    @Test(description = "Sign In submit button is visible")
    @Story("UI Elements")
    @Severity(SeverityLevel.CRITICAL)
    public void testSubmitButtonVisible() {
        assertTrue(loginPage.getSubmitButton().first().isVisible(),
                "Submit button should be visible");
    }

    @Test(description = "Forgot ID link is visible")
    @Story("UI Elements")
    @Severity(SeverityLevel.NORMAL)
    public void testForgotIdLinkVisible() {
        assertTrue(loginPage.getForgotIdLink().first().isVisible(),
                "Forgot ID link should be visible");
    }

    @Test(description = "Forgot Password link is visible")
    @Story("UI Elements")
    @Severity(SeverityLevel.NORMAL)
    public void testForgotPasswordLinkVisible() {
        assertTrue(loginPage.getForgotPasswordLink().first().isVisible(),
                "Forgot Password link should be visible");
    }

    @Test(description = "Enroll Now link is visible")
    @Story("UI Elements")
    @Severity(SeverityLevel.NORMAL)
    public void testEnrollNowLinkVisible() {
        assertTrue(loginPage.getEnrollNowLink().first().isVisible(),
                "Enroll Now link should be visible");
    }

    @Test(description = "Remember Me checkbox is visible")
    @Story("UI Elements")
    @Severity(SeverityLevel.MINOR)
    public void testRememberMeCheckboxVisible() {
        assertTrue(loginPage.getRememberMeCheckbox().isVisible(),
                "Remember Me checkbox should be visible");
    }

    @Test(description = "All login form elements are present together")
    @Story("UI Elements")
    @Severity(SeverityLevel.CRITICAL)
    public void testLoginFormDisplayed() {
        loginPage.assertLoginFormDisplayed();
    }
}
