package com.boa.automation.utils;

import com.microsoft.playwright.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Paths;

public final class BrowserManager {

    private static final Logger log = LoggerFactory.getLogger(BrowserManager.class);

    private BrowserManager() {}

    public static Playwright createPlaywright() {
        return Playwright.create();
    }

    public static Browser createBrowser(Playwright playwright) {
        String browserName = ConfigManager.getBrowser();
        boolean headless = ConfigManager.isHeadless();

        log.info("Launching browser: {} | headless: {}", browserName, headless);

        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions()
                .setHeadless(headless)
                .setSlowMo(headless ? 0 : 50);

        return switch (browserName.toLowerCase()) {
            case "firefox" -> playwright.firefox().launch(options);
            case "webkit"  -> playwright.webkit().launch(options);
            default        -> playwright.chromium().launch(options);
        };
    }

    public static BrowserContext createContext(Browser browser) {
        return browser.newContext(new Browser.NewContextOptions()
                .setViewportSize(1280, 720)
                .setIgnoreHTTPSErrors(true)
                .setRecordVideoDir(Paths.get("reports/videos")));
    }

    public static BrowserContext createMobileContext(Browser browser, String device) {
        // Common mobile devices
        return switch (device.toLowerCase()) {
            case "iphone13" -> browser.newContext(new Browser.NewContextOptions()
                    .setUserAgent("Mozilla/5.0 (iPhone; CPU iPhone OS 15_0 like Mac OS X) AppleWebKit/605.1.15")
                    .setViewportSize(390, 844)
                    .setDeviceScaleFactor(3)
                    .setIsMobile(true)
                    .setHasTouch(true));
            default -> browser.newContext(new Browser.NewContextOptions()
                    .setUserAgent("Mozilla/5.0 (Linux; Android 11; Pixel 5) AppleWebKit/537.36")
                    .setViewportSize(393, 851)
                    .setDeviceScaleFactor(2.75)
                    .setIsMobile(true)
                    .setHasTouch(true));
        };
    }

    public static Page createPage(BrowserContext context) {
        Page page = context.newPage();
        page.setDefaultTimeout(15_000);
        page.setDefaultNavigationTimeout(30_000);
        return page;
    }
}
