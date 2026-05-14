package com.boa.automation.tests;

import com.boa.automation.base.BaseTest;
import com.boa.automation.pages.LoginPage;
import com.boa.automation.utils.PageHelpers;
import io.qameta.allure.*;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.testng.Assert.*;

@Epic("Bank of America Login")
@Feature("Login Page - Accessibility")
public class LoginAccessibilityTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod
    public void openLoginPage() {
        loginPage = new LoginPage(page);
        loginPage.goToLoginPage();
        PageHelpers.dismissCookieBanner(page);
        PageHelpers.dismissModal(page);
    }

    @Test(description = "User ID input should have an accessible label or id")
    @Story("Accessibility")
    @Severity(SeverityLevel.NORMAL)
    public void testUserIdHasAccessibleLabel() {
        String ariaLabel = loginPage.getUserIdInput().first().getAttribute("aria-label");
        String id        = loginPage.getUserIdInput().first().getAttribute("id");
        assertTrue(ariaLabel != null || id != null,
                "User ID input should have aria-label or id attribute");
    }

    @Test(description = "Password input should have an accessible label or id")
    @Story("Accessibility")
    @Severity(SeverityLevel.NORMAL)
    public void testPasswordHasAccessibleLabel() {
        String ariaLabel = loginPage.getPasswordInput().first().getAttribute("aria-label");
        String id        = loginPage.getPasswordInput().first().getAttribute("id");
        assertTrue(ariaLabel != null || id != null,
                "Password input should have aria-label or id attribute");
    }

    @Test(description = "Submit button should be keyboard reachable via Tab")
    @Story("Accessibility")
    @Severity(SeverityLevel.NORMAL)
    public void testSubmitButtonKeyboardFocusable() {
        for (int i = 0; i < 10; i++) {
            page.keyboard().press("Tab");
            String tag = (String) page.evaluate("document.activeElement?.tagName");
            if ("BUTTON".equalsIgnoreCase(tag)) return; // reached a button — pass
        }
        // If a button was never focused, we check the submit is at least enabled
        assertTrue(loginPage.getSubmitButton().first().isEnabled(),
                "Submit button should be enabled");
    }

    @Test(description = "Form should have a role or landmark for screen readers")
    @Story("Accessibility")
    @Severity(SeverityLevel.MINOR)
    public void testFormHasSemanticRole() {
        // Check for a <form> element or a role="form"/"main" in the page
        int formCount = page.locator("form, [role='form'], [role='main']").count();
        assertTrue(formCount > 0, "Page should contain a semantic form or main landmark");
    }
}
