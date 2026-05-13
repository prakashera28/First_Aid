import { test, expect, devices } from "@playwright/test";
import { LoginPage } from "../pages/LoginPage";
import { TEST_USERS } from "../fixtures/testData";
import { setCookieConsent, dismissModal } from "../utils/helpers";

test.describe("Bank of America - Mobile Login", () => {
  test.use({ ...devices["iPhone 13"] });

  let loginPage: LoginPage;

  test.beforeEach(async ({ page }) => {
    loginPage = new LoginPage(page);
    await loginPage.goToLoginPage();
    await setCookieConsent(page);
    await dismissModal(page);
  });

  test("login page should load on mobile viewport", async ({ page }) => {
    await expect(page).toHaveURL(/bankofamerica\.com/);
  });

  test("login form elements should be visible on mobile", async () => {
    await loginPage.assertLoginFormDisplayed();
  });

  test("should be able to type in fields on mobile", async () => {
    await loginPage.enterUserId(TEST_USERS.invalidUser.userId);
    await loginPage.assertUserIdValue(TEST_USERS.invalidUser.userId);
  });

  test("should show error for invalid login on mobile", async () => {
    await loginPage.login(
      TEST_USERS.invalidUser.userId,
      TEST_USERS.invalidUser.password
    );
    await loginPage.assertErrorMessageVisible();
  });
});
