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
@Feature("Login Page - Field Interactions")
public class LoginFieldInteractionTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void openLoginPage() {
        loginPage = new LoginPage(page);
        loginPage.goToLoginPage();
        PageHelpers.dismissCookieBanner(page);
        PageHelpers.dismissModal(page);
    }

    @Test(description = "Should type in the User ID field")
    @Story("Field Input")
    @Severity(SeverityLevel.CRITICAL)
    public void testEnterUserId() {
        loginPage.enterUserId(TestData.INVALID_USER_ID);
        loginPage.assertUserIdValue(TestData.INVALID_USER_ID);
    }

    @Test(description = "Password field should be masked by default")
    @Story("Password Masking")
    @Severity(SeverityLevel.CRITICAL)
    public void testPasswordMaskedByDefault() {
        loginPage.assertPasswordMasked();
    }

    @Test(description = "Show/hide password toggle should change input type")
    @Story("Password Masking")
    @Severity(SeverityLevel.NORMAL)
    public void testPasswordToggle() {
        loginPage.enterPassword(TestData.INVALID_PASSWORD);
        loginPage.assertPasswordMasked();

        if (loginPage.getShowPasswordToggle().first().isVisible()) {
            loginPage.toggleShowPassword();
            loginPage.assertPasswordVisible();

            loginPage.toggleShowPassword();
            loginPage.assertPasswordMasked();
        }
    }

    @Test(description = "Remember Me checkbox can be checked")
    @Story("Remember Me")
    @Severity(SeverityLevel.NORMAL)
    public void testCheckRememberMe() {
        loginPage.checkRememberMe();
        loginPage.assertRememberMeChecked();
    }

    @Test(description = "Remember Me checkbox can be unchecked")
    @Story("Remember Me")
    @Severity(SeverityLevel.NORMAL)
    public void testUncheckRememberMe() {
        loginPage.checkRememberMe();
        loginPage.uncheckRememberMe();
        loginPage.assertRememberMeUnchecked();
    }

    @Test(description = "Re-entering User ID clears the previous value")
    @Story("Field Input")
    @Severity(SeverityLevel.NORMAL)
    public void testUserIdOverwrite() {
        loginPage.enterUserId("initialValue");
        loginPage.enterUserId(TestData.INVALID_USER_ID);
        loginPage.assertUserIdValue(TestData.INVALID_USER_ID);
    }
}
