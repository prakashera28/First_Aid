import { Page, Locator, expect } from "@playwright/test";
import { BasePage } from "./BasePage";

export class LoginPage extends BasePage {
  // --- Locators ---
  readonly signInButton: Locator;
  readonly userIdInput: Locator;
  readonly passwordInput: Locator;
  readonly submitButton: Locator;
  readonly rememberMeCheckbox: Locator;
  readonly forgotIdLink: Locator;
  readonly forgotPasswordLink: Locator;
  readonly errorMessage: Locator;
  readonly enrollNowLink: Locator;
  readonly showPasswordToggle: Locator;
  readonly cancelButton: Locator;
  readonly loginContainer: Locator;

  // URL constants
  static readonly BASE_URL = "https://www.bankofamerica.com";
  static readonly LOGIN_URL =
    "https://secure.bankofamerica.com/login/sign-in/signIn.go";

  constructor(page: Page) {
    super(page);

    // Header sign-in button on the main page
    this.signInButton = page.locator(
      '[id="header-signin-btn"], [aria-label*="Sign In"], .sign-in-btn, #signIn'
    );

    // Login form fields
    this.userIdInput = page.locator(
      '#onlineId1, [name="onlineId"], [id="userId"], input[placeholder*="User ID"], input[aria-label*="User ID"]'
    );

    this.passwordInput = page.locator(
      '#tlpvt, [name="passcode"], [id="password"], input[type="password"], input[aria-label*="Password"]'
    );

    this.submitButton = page.locator(
      '#btn-login, [id="signInBtn"], button[type="submit"], [aria-label*="Sign In"], .btn-login'
    );

    this.rememberMeCheckbox = page.locator(
      '#rememberIdCheckbox, [name="rememberMe"], [aria-label*="Remember"]'
    );

    this.forgotIdLink = page.locator(
      '[id="forgotId"], a:has-text("Forgot ID"), a[href*="forgotId"]'
    );

    this.forgotPasswordLink = page.locator(
      '[id="forgotPassword"], a:has-text("Forgot Password"), a[href*="forgotPassword"]'
    );

    this.errorMessage = page.locator(
      '.error-msg, [role="alert"], .login-error, #loginError, [aria-live="assertive"]'
    );

    this.enrollNowLink = page.locator(
      'a:has-text("Enroll Now"), a:has-text("Enroll"), [id="enrollNow"]'
    );

    this.showPasswordToggle = page.locator(
      '[aria-label*="Show password"], .show-password, [id="showPwd"]'
    );

    this.cancelButton = page.locator(
      'button:has-text("Cancel"), [id="cancelBtn"]'
    );

    this.loginContainer = page.locator(
      '.login-container, #loginContainer, [data-testid="login-form"]'
    );
  }

  // --- Navigation ---
  async goToLoginPage(): Promise<void> {
    await this.navigate(LoginPage.LOGIN_URL);
    await this.waitForPageLoad();
  }

  async goToHomePage(): Promise<void> {
    await this.navigate(LoginPage.BASE_URL);
    await this.waitForPageLoad();
  }

  // --- Actions ---
  async clickSignInButton(): Promise<void> {
    await this.signInButton.first().click();
    await this.page.waitForTimeout(1000);
  }

  async enterUserId(userId: string): Promise<void> {
    await this.userIdInput.first().clear();
    await this.userIdInput.first().fill(userId);
  }

  async enterPassword(password: string): Promise<void> {
    await this.passwordInput.first().clear();
    await this.passwordInput.first().fill(password);
  }

  async checkRememberMe(): Promise<void> {
    const isChecked = await this.rememberMeCheckbox.isChecked();
    if (!isChecked) {
      await this.rememberMeCheckbox.check();
    }
  }

  async uncheckRememberMe(): Promise<void> {
    const isChecked = await this.rememberMeCheckbox.isChecked();
    if (isChecked) {
      await this.rememberMeCheckbox.uncheck();
    }
  }

  async clickSubmitButton(): Promise<void> {
    await this.submitButton.first().click();
  }

  async clickForgotId(): Promise<void> {
    await this.forgotIdLink.first().click();
    await this.waitForPageLoad();
  }

  async clickForgotPassword(): Promise<void> {
    await this.forgotPasswordLink.first().click();
    await this.waitForPageLoad();
  }

  async clickEnrollNow(): Promise<void> {
    await this.enrollNowLink.first().click();
    await this.waitForPageLoad();
  }

  async toggleShowPassword(): Promise<void> {
    await this.showPasswordToggle.first().click();
  }

  async clickCancel(): Promise<void> {
    await this.cancelButton.first().click();
  }

  // --- Composite Login Action ---
  async login(userId: string, password: string): Promise<void> {
    await this.enterUserId(userId);
    await this.enterPassword(password);
    await this.clickSubmitButton();
  }

  async loginFromHomePage(userId: string, password: string): Promise<void> {
    await this.goToHomePage();
    await this.clickSignInButton();
    await this.login(userId, password);
  }

  // --- Assertions ---
  async assertUserIdFieldVisible(): Promise<void> {
    await expect(this.userIdInput.first()).toBeVisible();
  }

  async assertPasswordFieldVisible(): Promise<void> {
    await expect(this.passwordInput.first()).toBeVisible();
  }

  async assertSubmitButtonVisible(): Promise<void> {
    await expect(this.submitButton.first()).toBeVisible();
  }

  async assertErrorMessageVisible(): Promise<void> {
    await expect(this.errorMessage.first()).toBeVisible();
  }

  async assertErrorMessageText(expectedText: string): Promise<void> {
    await expect(this.errorMessage.first()).toContainText(expectedText);
  }

  async assertLoginFormDisplayed(): Promise<void> {
    await this.assertUserIdFieldVisible();
    await this.assertPasswordFieldVisible();
    await this.assertSubmitButtonVisible();
  }

  async assertRememberMeChecked(): Promise<void> {
    await expect(this.rememberMeCheckbox).toBeChecked();
  }

  async assertRememberMeUnchecked(): Promise<void> {
    await expect(this.rememberMeCheckbox).not.toBeChecked();
  }

  async assertPasswordFieldType(expectedType: "password" | "text"): Promise<void> {
    await expect(this.passwordInput.first()).toHaveAttribute(
      "type",
      expectedType
    );
  }

  async assertUserIdValue(expectedValue: string): Promise<void> {
    await expect(this.userIdInput.first()).toHaveValue(expectedValue);
  }

  async assertPageLoaded(): Promise<void> {
    await this.assertPageTitle("Bank of America");
  }

  async getErrorMessageText(): Promise<string> {
    return this.errorMessage.first().innerText();
  }
}
