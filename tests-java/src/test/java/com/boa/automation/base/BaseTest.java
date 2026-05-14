package com.boa.automation.base;

import com.boa.automation.utils.BrowserManager;
import com.boa.automation.utils.PageHelpers;
import com.boa.automation.utils.ScreenshotUtil;
import com.microsoft.playwright.*;
import io.qameta.allure.Attachment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.*;

public abstract class BaseTest {

    protected static final Logger log = LoggerFactory.getLogger(BaseTest.class);

    // Thread-local for parallel test support
    private static final ThreadLocal<Playwright>      playwrightHolder = new ThreadLocal<>();
    private static final ThreadLocal<Browser>         browserHolder    = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext>  contextHolder    = new ThreadLocal<>();
    private static final ThreadLocal<Page>            pageHolder       = new ThreadLocal<>();

    protected Playwright playwright;
    protected Browser     browser;
    protected BrowserContext context;
    protected Page        page;

    @BeforeMethod(alwaysRun = true)
    public void setUp(ITestResult result) {
        log.info("Setting up test: {}", result.getMethod().getMethodName());

        playwright = BrowserManager.createPlaywright();
        browser    = BrowserManager.createBrowser(playwright);
        context    = createContext(browser);
        page       = BrowserManager.createPage(context);

        playwrightHolder.set(playwright);
        browserHolder.set(browser);
        contextHolder.set(context);
        pageHolder.set(page);

        PageHelpers.clearBrowserStorage(context);
    }

    // Subclasses can override to use a mobile context
    protected BrowserContext createContext(Browser browser) {
        return BrowserManager.createContext(browser);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            log.error("Test FAILED: {}", result.getMethod().getMethodName());
            captureFailureScreenshot(result.getMethod().getMethodName());
        }

        try {
            if (page       != null) page.close();
            if (context    != null) context.close();
            if (browser    != null) browser.close();
            if (playwright != null) playwright.close();
        } finally {
            playwrightHolder.remove();
            browserHolder.remove();
            contextHolder.remove();
            pageHolder.remove();
        }
    }

    @Attachment(value = "Failure Screenshot", type = "image/png")
    private byte[] captureFailureScreenshot(String testName) {
        return ScreenshotUtil.capture(page, testName);
    }
}
