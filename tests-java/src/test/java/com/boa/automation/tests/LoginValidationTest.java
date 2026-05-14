package com.boa.automation.tests;

import com.boa.automation.base.BaseTest;
import com.boa.automation.fixtures.TestData;
import com.boa.automation.pages.LoginPage;
import com.boa.automation.utils.PageHelpers;
import io.qameta.allure.*;
import org.testng.annotations.*;

import static org.testng.Assert.*;

@Epic("Bank of America Login")
@Feature("Login Page - Validation")
public class LoginValidationTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void openLoginPage() {
        loginPage = new LoginPage(page);
        loginPage.goToLoginPage();
        PageHelpers.dismissCookieBanner(page);
        PageHelpers.dismissModal(page);
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return TestData.invalidCredentialPairs();
    }

    @Test(description = "Error shown for empty User ID and Password")
    @Story("Empty Field Validation")
    @Severity(SeverityLevel.CRITICAL)
    public void testErrorOnEmptyBothFields() {
        loginPage.login(TestData.EMPTY, TestData.EMPTY);
        loginPage.assertErrorMessageVisible();
    }

    @Test(description = "Error shown for empty User ID")
    @Story("Empty Field Validation")
    @Severity(SeverityLevel.CRITICAL)
    public void testErrorOnEmptyUserId() {
        loginPage.login(TestData.EMPTY, TestData.INVALID_PASSWORD);
        loginPage.assertErrorMessageVisible();
    }

    @Test(description = "Error shown for empty Password")
    @Story("Empty Field Validation")
    @Severity(SeverityLevel.CRITICAL)
    public void testErrorOnEmptyPassword() {
        loginPage.login(TestData.INVALID_USER_ID, TestData.EMPTY);
        loginPage.assertErrorMessageVisible();
    }

    @Test(description = "Error shown for invalid credentials",
          dataProvider = "invalidCredentials")
    @Story("Invalid Credentials")
    @Severity(SeverityLevel.CRITICAL)
    public void testErrorOnInvalidCredentials(String userId, String password) {
        loginPage.login(userId, password);
        loginPage.assertErrorMessageVisible();
    }

    @Test(description = "Error message text matches expected pattern")
    @Story("Invalid Credentials")
    @Severity(SeverityLevel.NORMAL)
    public void testErrorMessageText() {
        loginPage.login(TestData.INVALID_USER_ID, TestData.INVALID_PASSWORD);
        loginPage.assertErrorMessageVisible();
        String errorText = loginPage.getErrorMessageText().toLowerCase();
        boolean matchesPattern = errorText.matches(".*(" + TestData.ERROR_INVALID_CREDENTIALS + ").*");
        assertTrue(matchesPattern,
                "Error text '" + errorText + "' should match pattern: " + TestData.ERROR_INVALID_CREDENTIALS);
    }
}
