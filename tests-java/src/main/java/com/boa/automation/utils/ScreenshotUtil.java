package com.boa.automation.utils;

import com.microsoft.playwright.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtil {

    private static final Logger log = LoggerFactory.getLogger(ScreenshotUtil.class);
    private static final String SCREENSHOT_DIR = "reports/screenshots";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private ScreenshotUtil() {}

    public static byte[] capture(Page page, String testName) {
        try {
            Path dir = Paths.get(SCREENSHOT_DIR);
            Files.createDirectories(dir);

            String fileName = testName.replaceAll("[^a-zA-Z0-9_]", "_")
                    + "_" + LocalDateTime.now().format(FMT) + ".png";
            Path filePath = dir.resolve(fileName);

            byte[] bytes = page.screenshot(new Page.ScreenshotOptions()
                    .setPath(filePath)
                    .setFullPage(true));
            log.info("Screenshot saved: {}", filePath);
            return bytes;
        } catch (Exception e) {
            log.warn("Failed to capture screenshot for '{}': {}", testName, e.getMessage());
            return new byte[0];
        }
    }
}
