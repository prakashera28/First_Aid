package com.boa.automation.tests;

import com.boa.automation.base.BaseTest;
import com.boa.automation.fixtures.TestData;
import com.boa.automation.pages.LoginPage;
import com.boa.automation.utils.BrowserManager;
import com.boa.automation.utils.PageHelpers;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

@Epic("Bank of America Login")
@Feature("Mobile Login")
public class LoginMobileTest extends BaseTest {

    private LoginPage loginPage;

    @Override
    protected BrowserContext createContext(Browser browser) {
        return BrowserManager.createMobileContext(browser, "iphone13");
    }

    @BeforeMethod
    public void openLoginPage() {
        loginPage = new LoginPage(page);
        loginPage.goToLoginPage();
        PageHelpers.dismissCookieBanner(page);
        PageHelpers.dismissModal(page);
    }

    @Test(description = "Login page loads on mobile viewport")
    @Story("Mobile UI")
    @Severity(SeverityLevel.CRITICAL)
    public void testPageLoadsOnMobile() {
        assertTrue(page.url().contains("bankofamerica.com"),
                "URL should contain 'bankofamerica.com' on mobile");
    }

    @Test(description = "Login form elements visible on mobile")
    @Story("Mobile UI")
    @Severity(SeverityLevel.CRITICAL)
    public void testLoginFormVisibleOnMobile() {
        loginPage.assertLoginFormDisplayed();
    }

    @Test(description = "Can type in User ID field on mobile")
    @Story("Mobile Interaction")
    @Severity(SeverityLevel.CRITICAL)
    public void testEnterUserIdOnMobile() {
        loginPage.enterUserId(TestData.INVALID_USER_ID);
        loginPage.assertUserIdValue(TestData.INVALID_USER_ID);
    }

    @Test(description = "Invalid login shows error on mobile")
    @Story("Mobile Validation")
    @Severity(SeverityLevel.CRITICAL)
    public void testInvalidLoginOnMobile() {
        loginPage.login(TestData.INVALID_USER_ID, TestData.INVALID_PASSWORD);
        loginPage.assertErrorMessageVisible();
    }
}
