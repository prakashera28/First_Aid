import { Page, Locator, expect } from "@playwright/test";
import { BasePage } from "./BasePage";

export class DashboardPage extends BasePage {
  readonly welcomeMessage: Locator;
  readonly accountSummary: Locator;
  readonly signOutButton: Locator;
  readonly userGreeting: Locator;
  readonly accountsSection: Locator;

  constructor(page: Page) {
    super(page);

    this.welcomeMessage = page.locator(
      '.welcome-msg, [aria-label*="Welcome"], .greeting, h1:has-text("Welcome")'
    );

    this.accountSummary = page.locator(
      '.account-summary, #accountSummary, [data-testid="account-summary"]'
    );

    this.signOutButton = page.locator(
      'a:has-text("Sign Out"), button:has-text("Sign Out"), [id="signOut"]'
    );

    this.userGreeting = page.locator(
      '.user-greeting, .welcome-name, [aria-label*="account holder"]'
    );

    this.accountsSection = page.locator(
      '.accounts-container, #myAccounts, [data-testid="accounts"]'
    );
  }

  async signOut(): Promise<void> {
    await this.signOutButton.first().click();
    await this.waitForPageLoad();
  }

  async assertDashboardLoaded(): Promise<void> {
    await expect(this.page).toHaveURL(/secure\.bankofamerica\.com/);
  }

  async assertWelcomeMessageVisible(): Promise<void> {
    await expect(this.welcomeMessage.first()).toBeVisible();
  }

  async assertAccountSummaryVisible(): Promise<void> {
    await expect(this.accountSummary.first()).toBeVisible();
  }

  async getWelcomeText(): Promise<string> {
    return this.welcomeMessage.first().innerText();
  }
}
