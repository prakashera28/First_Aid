package com.boa.automation.tests;

import com.boa.automation.base.BaseTest;
import com.boa.automation.fixtures.TestData;
import com.boa.automation.pages.LoginPage;
import com.boa.automation.utils.PageHelpers;
import io.qameta.allure.*;
import org.testng.annotations.*;

import static org.testng.Assert.*;

@Epic("Bank of America Login")
@Feature("Login Page - Security")
public class LoginSecurityTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void openLoginPage() {
        loginPage = new LoginPage(page);
        loginPage.goToLoginPage();
        PageHelpers.dismissCookieBanner(page);
        PageHelpers.dismissModal(page);
    }

    @DataProvider(name = "securityInputs")
    public Object[][] securityInputs() {
        return TestData.securityInputPairs();
    }

    @Test(description = "SQL injection in credentials should not succeed",
          dataProvider = "securityInputs")
    @Story("Input Security")
    @Severity(SeverityLevel.CRITICAL)
    public void testMaliciousInputDoesNotSucceed(String userId, String password) {
        loginPage.login(userId, password);
        // Should stay on bankofamerica.com and never reach an authenticated page
        assertTrue(page.url().contains("bankofamerica.com"),
                "Page should remain on BofA domain after injection attempt");
    }

    @Test(description = "XSS payload in User ID field should be stored as plain text")
    @Story("Input Security")
    @Severity(SeverityLevel.CRITICAL)
    public void testXssInUserIdIsNotExecuted() {
        loginPage.enterUserId(TestData.XSS_PAYLOAD);
        String value = loginPage.getUserIdInput().first().inputValue();
        assertFalse(value.contains("<script>"),
                "XSS payload should be sanitised or rejected — raw <script> tag must not remain");
    }

    @Test(description = "Password field type should always be 'password' by default")
    @Story("Password Security")
    @Severity(SeverityLevel.CRITICAL)
    public void testPasswordFieldTypeIsPassword() {
        loginPage.enterPassword(TestData.INVALID_PASSWORD);
        loginPage.assertPasswordMasked();
    }

    @Test(description = "Oversized User ID input should not crash the page")
    @Story("Input Security")
    @Severity(SeverityLevel.NORMAL)
    public void testLongUserIdHandledGracefully() {
        loginPage.enterUserId(TestData.LONG_USER_ID);
        assertFalse(page.url().toLowerCase().contains("error"),
                "Page should not navigate to an error URL after long input");
    }

    @Test(description = "Special characters in credentials should not cause server errors")
    @Story("Input Security")
    @Severity(SeverityLevel.NORMAL)
    public void testSpecialCharactersHandledGracefully() {
        loginPage.login(TestData.SPECIAL_CHARS, TestData.SPECIAL_CHARS);
        // Should show a form error, not a 5xx server error page
        assertFalse(page.url().toLowerCase().contains("500"),
                "Server error page should not appear for special-character input");
    }
}
