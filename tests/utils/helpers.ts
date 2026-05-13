import { Page, BrowserContext } from "@playwright/test";
import * as fs from "fs";
import * as path from "path";

export async function clearBrowserStorage(context: BrowserContext): Promise<void> {
  await context.clearCookies();
}

export async function setCookieConsent(page: Page): Promise<void> {
  // Accept cookies/consent banners that may block login form
  const consentSelectors = [
    'button:has-text("Accept")',
    'button:has-text("Accept All")',
    'button:has-text("I Agree")',
    '[id*="accept"], [class*="accept-cookie"]',
    '#truste-consent-button',
  ];

  for (const selector of consentSelectors) {
    try {
      const btn = page.locator(selector).first();
      if (await btn.isVisible({ timeout: 2000 })) {
        await btn.click();
        break;
      }
    } catch {
      // No consent banner found, continue
    }
  }
}

export async function dismissModal(page: Page): Promise<void> {
  const closeSelectors = [
    'button[aria-label="Close"]',
    '.modal-close',
    '[data-dismiss="modal"]',
    'button:has-text("×")',
  ];

  for (const selector of closeSelectors) {
    try {
      const btn = page.locator(selector).first();
      if (await btn.isVisible({ timeout: 2000 })) {
        await btn.click();
        break;
      }
    } catch {
      // No modal found, continue
    }
  }
}

export function ensureDir(dirPath: string): void {
  if (!fs.existsSync(dirPath)) {
    fs.mkdirSync(dirPath, { recursive: true });
  }
}

export async function saveScreenshot(page: Page, testName: string): Promise<void> {
  const screenshotDir = path.join("./reports/screenshots");
  ensureDir(screenshotDir);
  const fileName = `${testName.replace(/\s+/g, "_")}_${Date.now()}.png`;
  await page.screenshot({ path: path.join(screenshotDir, fileName), fullPage: true });
}

export async function waitForNetworkQuiet(page: Page, timeout = 5000): Promise<void> {
  await page.waitForLoadState("networkidle", { timeout }).catch(() => {
    // Fallback: just wait for DOM
  });
}

export function generateRandomUserId(prefix = "user"): string {
  return `${prefix}_${Math.random().toString(36).substring(2, 10)}`;
}
