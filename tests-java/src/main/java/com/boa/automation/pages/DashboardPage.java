package com.boa.automation.pages;

import com.microsoft.playwright.*;


public class DashboardPage extends BasePage {

    private final Locator welcomeMessage;
    private final Locator accountSummary;
    private final Locator signOutButton;
    private final Locator userGreeting;
    private final Locator accountsSection;

    public DashboardPage(Page page) {
        super(page);

        welcomeMessage = page.locator(
            ".welcome-msg, [aria-label*='Welcome'], .greeting, h1:has-text('Welcome')"
        );
        accountSummary = page.locator(
            ".account-summary, #accountSummary, [data-testid='account-summary']"
        );
        signOutButton = page.locator(
            "a:has-text('Sign Out'), button:has-text('Sign Out'), #signOut"
        );
        userGreeting = page.locator(
            ".user-greeting, .welcome-name, [aria-label*='account holder']"
        );
        accountsSection = page.locator(
            ".accounts-container, #myAccounts, [data-testid='accounts']"
        );
    }

    public void signOut() {
        signOutButton.first().click();
        waitForPageLoad();
    }

    // --- Assertions ---
    public void assertDashboardLoaded() {
        assertUrl("secure.bankofamerica.com");
    }

    public void assertWelcomeMessageVisible() {
        assertVisible(welcomeMessage.first(), "Welcome message");
    }

    public void assertAccountSummaryVisible() {
        assertVisible(accountSummary.first(), "Account summary");
    }

    public String getWelcomeText() {
        return welcomeMessage.first().innerText();
    }
}
