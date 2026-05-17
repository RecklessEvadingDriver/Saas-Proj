const cache = require('../config/cache');
const SearchLog = require('../models/SearchLog');
const scrapeAmazon = require('./scrapers/amazon');
const scrapeFlipkart = require('./scrapers/flipkart');
const scrapeCroma = require('./scrapers/croma');
const scrapeRelianceDigital = require('./scrapers/relianceDigital');

const scrapers = [
  { name: 'Amazon India', run: scrapeAmazon },
  { name: 'Flipkart', run: scrapeFlipkart },
  { name: 'Croma', run: scrapeCroma },
  { name: 'Reliance Digital', run: scrapeRelianceDigital }
];

async function runScraper(scraper, query) {
  try {
    return await scraper.run(query);
  } catch (error) {
    console.warn(`${scraper.name} scraper failed:`, error.message);
    return [];
  }
}

async function logSearch(query, results) {
  try {
    await SearchLog.create({
      query,
      resultCount: results.length,
      platforms: [...new Set(results.map(item => item.platform))]
    });
  } catch (error) {
    console.warn('Search log skipped:', error.message);
  }
}

async function searchProducts(query) {
  const normalizedQuery = query.trim().toLowerCase();
  const cacheKey = `search:${normalizedQuery}`;
  const cached = cache.get(cacheKey);
  if (cached) return cached;

  const settled = await Promise.all(scrapers.map(scraper => runScraper(scraper, normalizedQuery)));
  const deduped = new Map();
  settled.flat().forEach(product => {
    if (!product.title || !product.link || !product.priceValue) return;
    const key = `${product.platform}:${product.link}`;
    deduped.set(key, product);
  });

  const results = [...deduped.values()].sort((a, b) => a.priceValue - b.priceValue);
  if (results[0]) results[0].isBestDeal = true;

  const response = results.map(({ priceValue, ...publicProduct }) => publicProduct);
  cache.set(cacheKey, response);
  await logSearch(query, response);
  return response;
}

module.exports = { searchProducts };
