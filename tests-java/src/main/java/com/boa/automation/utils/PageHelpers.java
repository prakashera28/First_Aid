package com.boa.automation.utils;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PageHelpers {

    private static final Logger log = LoggerFactory.getLogger(PageHelpers.class);

    private static final String[] CONSENT_SELECTORS = {
        "button:has-text('Accept')",
        "button:has-text('Accept All')",
        "button:has-text('I Agree')",
        "#truste-consent-button",
        "[id*='accept-cookie']",
        "[class*='accept-cookie']"
    };

    private static final String[] MODAL_CLOSE_SELECTORS = {
        "button[aria-label='Close']",
        ".modal-close",
        "[data-dismiss='modal']",
        "button:has-text('×')"
    };

    private PageHelpers() {}

    public static void dismissCookieBanner(Page page) {
        for (String selector : CONSENT_SELECTORS) {
            try {
                Locator btn = page.locator(selector).first();
                if (btn.isVisible(new Locator.IsVisibleOptions().setTimeout(2000))) {
                    btn.click();
                    log.info("Dismissed cookie banner via: {}", selector);
                    return;
                }
            } catch (Exception ignored) {
                // Not present — try next
            }
        }
    }

    public static void dismissModal(Page page) {
        for (String selector : MODAL_CLOSE_SELECTORS) {
            try {
                Locator btn = page.locator(selector).first();
                if (btn.isVisible(new Locator.IsVisibleOptions().setTimeout(2000))) {
                    btn.click();
                    log.info("Dismissed modal via: {}", selector);
                    return;
                }
            } catch (Exception ignored) {
                // Not present — try next
            }
        }
    }

    public static void clearBrowserStorage(BrowserContext context) {
        context.clearCookies();
    }
}
