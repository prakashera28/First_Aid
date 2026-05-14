package com.boa.automation.pages;

import com.microsoft.playwright.*;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public abstract class BasePage {

    protected final Page page;
    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected BasePage(Page page) {
        this.page = page;
    }

    // --- Navigation ---
    public void navigate(String url) {
        log.info("Navigating to: {}", url);
        page.navigate(url, new Page.NavigateOptions()
                .setWaitUntil(com.microsoft.playwright.options.WaitUntilState.DOMCONTENTLOADED));
    }

    public String getTitle() {
        return page.title();
    }

    public String getCurrentUrl() {
        return page.url();
    }

    // --- Wait helpers ---
    public void waitForPageLoad() {
        page.waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    public void waitForNetworkIdle() {
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }

    public void waitForVisible(String selector) {
        page.waitForSelector(selector, new Page.WaitForSelectorOptions()
                .setState(WaitForSelectorState.VISIBLE));
    }

    public void waitForVisible(Locator locator) {
        locator.waitFor(new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE));
    }

    // --- Element state ---
    public boolean isVisible(Locator locator) {
        return locator.isVisible();
    }

    public boolean isEnabled(Locator locator) {
        return locator.isEnabled();
    }

    public boolean isChecked(Locator locator) {
        return locator.isChecked();
    }

    // --- Scroll ---
    public void scrollIntoView(Locator locator) {
        locator.scrollIntoViewIfNeeded();
    }

    // --- Assertions (framework-independent — throws AssertionError) ---
    public void assertTitle(String expectedTitle) {
        if (!page.title().toLowerCase().contains(expectedTitle.toLowerCase()))
            throw new AssertionError("Expected page title to contain '" + expectedTitle + "' but was: " + page.title());
    }

    public void assertUrl(String partialUrl) {
        if (!page.url().toLowerCase().contains(partialUrl.toLowerCase()))
            throw new AssertionError("Expected URL to contain '" + partialUrl + "' but was: " + page.url());
    }

    public void assertVisible(Locator locator, String elementName) {
        if (!locator.isVisible())
            throw new AssertionError(elementName + " should be visible");
    }

    public void assertText(Locator locator, String expectedText) {
        String actual = locator.innerText();
        if (!actual.toLowerCase().contains(expectedText.toLowerCase()))
            throw new AssertionError("Expected text to contain '" + expectedText + "' but was: " + actual);
    }

    public void assertAttributeValue(Locator locator, String attr, String expected) {
        String actual = locator.getAttribute(attr);
        if (!expected.equals(actual))
            throw new AssertionError("Expected attribute '" + attr + "' = '" + expected + "' but was: " + actual);
    }

    public void assertInputValue(Locator locator, String expected) {
        String actual = locator.inputValue();
        if (!expected.equals(actual))
            throw new AssertionError("Expected input value '" + expected + "' but was: " + actual);
    }
}
