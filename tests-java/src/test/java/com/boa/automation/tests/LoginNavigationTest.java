package com.boa.automation.tests;

import com.boa.automation.base.BaseTest;
import com.boa.automation.pages.LoginPage;
import com.boa.automation.utils.PageHelpers;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

@Epic("Bank of America Login")
@Feature("Login Page - Navigation Links")
public class LoginNavigationTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void openLoginPage() {
        loginPage = new LoginPage(page);
        loginPage.goToLoginPage();
        PageHelpers.dismissCookieBanner(page);
        PageHelpers.dismissModal(page);
    }

    @Test(description = "Forgot ID link navigates to Forgot ID page")
    @Story("Navigation")
    @Severity(SeverityLevel.NORMAL)
    public void testForgotIdNavigation() {
        loginPage.clickForgotId();
        String url = page.url().toLowerCase();
        assertTrue(url.contains("forgotid") || url.contains("forgot-id") || url.contains("forgot_id"),
                "URL should contain forgotId after clicking the link, but was: " + page.url());
    }

    @Test(description = "Forgot Password link navigates to Forgot Password page")
    @Story("Navigation")
    @Severity(SeverityLevel.NORMAL)
    public void testForgotPasswordNavigation() {
        loginPage.clickForgotPassword();
        String url = page.url().toLowerCase();
        assertTrue(url.contains("forgotpassword") || url.contains("forgot-password"),
                "URL should contain forgotPassword, but was: " + page.url());
    }

    @Test(description = "Enroll Now link navigates to enrollment page")
    @Story("Navigation")
    @Severity(SeverityLevel.NORMAL)
    public void testEnrollNowNavigation() {
        loginPage.clickEnrollNow();
        String url = page.url().toLowerCase();
        assertTrue(url.contains("enroll"),
                "URL should contain 'enroll', but was: " + page.url());
    }
}
