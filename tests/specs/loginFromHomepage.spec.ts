import { test, expect } from "@playwright/test";
import { LoginPage } from "../pages/LoginPage";
import { TEST_USERS } from "../fixtures/testData";
import { setCookieConsent, dismissModal } from "../utils/helpers";

test.describe("Bank of America - Login via Homepage", () => {
  let loginPage: LoginPage;

  test.beforeEach(async ({ page }) => {
    loginPage = new LoginPage(page);
    await loginPage.goToHomePage();
    await setCookieConsent(page);
    await dismissModal(page);
  });

  test("homepage should load successfully", async ({ page }) => {
    await expect(page).toHaveURL(/bankofamerica\.com/);
    await loginPage.assertPageTitle("Bank of America");
  });

  test("sign-in button should be visible on homepage", async () => {
    await expect(loginPage.signInButton.first()).toBeVisible();
  });

  test("clicking Sign In button should reveal login form", async () => {
    await loginPage.clickSignInButton();
    await loginPage.assertLoginFormDisplayed();
  });

  test("should be able to enter credentials after clicking sign-in", async () => {
    await loginPage.clickSignInButton();
    await loginPage.enterUserId(TEST_USERS.invalidUser.userId);
    await loginPage.enterPassword(TEST_USERS.invalidUser.password);
    await loginPage.assertUserIdValue(TEST_USERS.invalidUser.userId);
  });

  test("should show error for invalid credentials submitted from homepage flow", async () => {
    await loginPage.clickSignInButton();
    await loginPage.login(
      TEST_USERS.invalidUser.userId,
      TEST_USERS.invalidUser.password
    );
    await loginPage.assertErrorMessageVisible();
  });
});
