const { chromium } = require('playwright');
const { antiBlockHeaders } = require('../utils/httpClient');
const env = require('../config/env');

let browserPromise;

async function getBrowser() {
  if (!browserPromise) {
    browserPromise = chromium.launch({ headless: true, args: ['--no-sandbox', '--disable-setuid-sandbox'] });
  }
  return browserPromise;
}

async function fetchRenderedHtml(url) {
  const browser = await getBrowser();
  const page = await browser.newPage({ extraHTTPHeaders: antiBlockHeaders() });
  try {
    await page.goto(url, { waitUntil: 'domcontentloaded', timeout: env.requestTimeoutMs });
    await page.waitForTimeout(1200);
    return await page.content();
  } finally {
    await page.close();
  }
}

async function closeBrowser() {
  if (browserPromise) {
    const browser = await browserPromise;
    await browser.close();
    browserPromise = null;
  }
}

module.exports = { fetchRenderedHtml, closeBrowser };
