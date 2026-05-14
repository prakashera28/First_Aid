package com.boa.automation.tests;

import com.boa.automation.base.BaseTest;
import com.boa.automation.fixtures.TestData;
import com.boa.automation.pages.LoginPage;
import com.boa.automation.utils.PageHelpers;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

@Epic("Bank of America Login")
@Feature("Homepage → Sign-In Flow")
public class LoginFromHomepageTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void openHomePage() {
        loginPage = new LoginPage(page);
        loginPage.goToHomePage();
        PageHelpers.dismissCookieBanner(page);
        PageHelpers.dismissModal(page);
    }

    @Test(description = "Homepage loads with correct title")
    @Story("Homepage")
    @Severity(SeverityLevel.CRITICAL)
    public void testHomepageLoads() {
        assertTrue(page.url().contains("bankofamerica.com"),
                "URL should contain 'bankofamerica.com'");
        loginPage.assertPageLoaded();
    }

    @Test(description = "Sign In button is visible on homepage")
    @Story("Homepage")
    @Severity(SeverityLevel.CRITICAL)
    public void testSignInButtonVisible() {
        assertTrue(loginPage.getSignInButton().first().isVisible(),
                "Sign In button should be visible on homepage");
    }

    @Test(description = "Clicking Sign In reveals the login form")
    @Story("Homepage → Login Form")
    @Severity(SeverityLevel.CRITICAL)
    public void testClickSignInShowsForm() {
        loginPage.clickSignInButton();
        loginPage.assertLoginFormDisplayed();
    }

    @Test(description = "Can enter credentials after clicking Sign In on homepage")
    @Story("Homepage → Login Form")
    @Severity(SeverityLevel.CRITICAL)
    public void testEnterCredentialsFromHomepage() {
        loginPage.clickSignInButton();
        loginPage.enterUserId(TestData.INVALID_USER_ID);
        loginPage.assertUserIdValue(TestData.INVALID_USER_ID);
    }

    @Test(description = "Invalid credentials submitted from homepage show error")
    @Story("Homepage → Login Form")
    @Severity(SeverityLevel.CRITICAL)
    public void testInvalidLoginFromHomepage() {
        loginPage.clickSignInButton();
        loginPage.login(TestData.INVALID_USER_ID, TestData.INVALID_PASSWORD);
        loginPage.assertErrorMessageVisible();
    }
}
