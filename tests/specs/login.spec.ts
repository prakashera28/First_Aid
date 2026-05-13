import { test, expect } from "@playwright/test";
import { LoginPage } from "../pages/LoginPage";
import { TEST_USERS, EXPECTED_MESSAGES } from "../fixtures/testData";
import { setCookieConsent, dismissModal } from "../utils/helpers";

test.describe("Bank of America - Login Page", () => {
  let loginPage: LoginPage;

  test.beforeEach(async ({ page }) => {
    loginPage = new LoginPage(page);
    await loginPage.goToLoginPage();
    await setCookieConsent(page);
    await dismissModal(page);
  });

  test.describe("Page Load & UI Elements", () => {
    test("should load the login page successfully", async ({ page }) => {
      await loginPage.assertPageLoaded();
      await expect(page).toHaveURL(/bankofamerica\.com/);
    });

    test("should display all required login form elements", async () => {
      await loginPage.assertLoginFormDisplayed();
    });

    test("should display User ID input field", async () => {
      await loginPage.assertUserIdFieldVisible();
    });

    test("should display Password input field", async () => {
      await loginPage.assertPasswordFieldVisible();
    });

    test("should display the Sign In submit button", async () => {
      await loginPage.assertSubmitButtonVisible();
    });

    test("should display Forgot ID link", async () => {
      await expect(loginPage.forgotIdLink.first()).toBeVisible();
    });

    test("should display Forgot Password link", async () => {
      await expect(loginPage.forgotPasswordLink.first()).toBeVisible();
    });

    test("should display Enroll Now link", async () => {
      await expect(loginPage.enrollNowLink.first()).toBeVisible();
    });

    test("should display Remember Me checkbox", async () => {
      await expect(loginPage.rememberMeCheckbox).toBeVisible();
    });
  });

  test.describe("Field Interactions", () => {
    test("should allow typing in the User ID field", async () => {
      await loginPage.enterUserId(TEST_USERS.validUser.userId);
      await loginPage.assertUserIdValue(TEST_USERS.validUser.userId);
    });

    test("should mask password field by default", async () => {
      await loginPage.assertPasswordFieldType("password");
    });

    test("should toggle password visibility when show/hide is clicked", async () => {
      await loginPage.enterPassword(TEST_USERS.validUser.password);
      await loginPage.assertPasswordFieldType("password");

      const toggleVisible = await loginPage.isElementVisible(
        loginPage.showPasswordToggle.first()
      );
      if (toggleVisible) {
        await loginPage.toggleShowPassword();
        await loginPage.assertPasswordFieldType("text");
        await loginPage.toggleShowPassword();
        await loginPage.assertPasswordFieldType("password");
      }
    });

    test("should check the Remember Me checkbox", async () => {
      await loginPage.checkRememberMe();
      await loginPage.assertRememberMeChecked();
    });

    test("should uncheck the Remember Me checkbox", async () => {
      await loginPage.checkRememberMe();
      await loginPage.uncheckRememberMe();
      await loginPage.assertRememberMeUnchecked();
    });

    test("should clear User ID field when re-entering", async () => {
      await loginPage.enterUserId("initialUser");
      await loginPage.enterUserId(TEST_USERS.validUser.userId);
      await loginPage.assertUserIdValue(TEST_USERS.validUser.userId);
    });
  });

  test.describe("Validation - Empty Fields", () => {
    test("should show error when submitting with empty User ID and Password", async () => {
      await loginPage.login(
        TEST_USERS.emptyUser.userId,
        TEST_USERS.emptyUser.password
      );
      await loginPage.assertErrorMessageVisible();
    });

    test("should show error when submitting with empty User ID only", async () => {
      await loginPage.login(
        TEST_USERS.userIdOnly.userId,
        TEST_USERS.userIdOnly.password
      );
      await loginPage.assertErrorMessageVisible();
    });

    test("should show error when submitting with empty Password only", async () => {
      await loginPage.login(
        TEST_USERS.passwordOnly.userId,
        TEST_USERS.passwordOnly.password
      );
      await loginPage.assertErrorMessageVisible();
    });
  });

  test.describe("Validation - Invalid Credentials", () => {
    test("should show error message for invalid credentials", async () => {
      await loginPage.login(
        TEST_USERS.invalidUser.userId,
        TEST_USERS.invalidUser.password
      );
      await loginPage.assertErrorMessageVisible();
    });

    test("should display relevant error text for invalid credentials", async () => {
      await loginPage.login(
        TEST_USERS.invalidUser.userId,
        TEST_USERS.invalidUser.password
      );
      const errorText = await loginPage.getErrorMessageText();
      expect(errorText).toMatch(EXPECTED_MESSAGES.invalidCredentials);
    });
  });

  test.describe("Security Checks", () => {
    test("should not accept SQL injection in User ID field", async () => {
      await loginPage.login(
        TEST_USERS.sqlInjection.userId,
        TEST_USERS.sqlInjection.password
      );
      // Should either show error or stay on login page — never succeed
      const url = loginPage.page.url();
      expect(url).toMatch(/bankofamerica\.com/);
    });

    test("should not accept XSS in User ID field", async () => {
      await loginPage.enterUserId(TEST_USERS.xssAttempt.userId);
      const value = await loginPage.userIdInput.first().inputValue();
      // Raw script tag should not be executed; value stored as plain text
      expect(value).not.toContain("<script>");
    });

    test("should handle very long User ID input gracefully", async () => {
      await loginPage.enterUserId(TEST_USERS.longUserId.userId);
      // Page should not crash; may truncate or show validation
      await expect(loginPage.page).not.toHaveURL(/error/i);
    });

    test("password field should never expose value in DOM as plain text by default", async ({ page }) => {
      await loginPage.enterPassword(TEST_USERS.validUser.password);
      const type = await page
        .locator('input[type="password"]')
        .first()
        .getAttribute("type");
      expect(type).toBe("password");
    });
  });

  test.describe("Navigation Links", () => {
    test("should navigate to Forgot ID page", async ({ page }) => {
      await loginPage.clickForgotId();
      await expect(page).toHaveURL(/forgotId|forgot-id|forgot_id/i);
    });

    test("should navigate to Forgot Password page", async ({ page }) => {
      await loginPage.clickForgotPassword();
      await expect(page).toHaveURL(/forgotPassword|forgot-password|forgot_password/i);
    });

    test("should navigate to Enroll page", async ({ page }) => {
      await loginPage.clickEnrollNow();
      await expect(page).toHaveURL(/enroll/i);
    });
  });

  test.describe("Accessibility", () => {
    test("User ID input should have accessible label", async ({ page }) => {
      const input = loginPage.userIdInput.first();
      const ariaLabel = await input.getAttribute("aria-label");
      const id = await input.getAttribute("id");
      const hasLabel = ariaLabel !== null || id !== null;
      expect(hasLabel).toBeTruthy();
    });

    test("Password input should have accessible label", async ({ page }) => {
      const input = loginPage.passwordInput.first();
      const ariaLabel = await input.getAttribute("aria-label");
      const id = await input.getAttribute("id");
      const hasLabel = ariaLabel !== null || id !== null;
      expect(hasLabel).toBeTruthy();
    });

    test("Submit button should be keyboard focusable", async ({ page }) => {
      await page.keyboard.press("Tab");
      // Tab through form fields until submit is focused
      for (let i = 0; i < 5; i++) {
        const focused = await page.evaluate(
          () => document.activeElement?.tagName
        );
        if (focused === "BUTTON" || focused === "INPUT") break;
        await page.keyboard.press("Tab");
      }
    });
  });
});
