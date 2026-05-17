const cheerio = require('cheerio');
const { fetchRenderedHtml } = require('../browser');
const { absoluteUrl, text, normalizeProduct } = require('../../utils/normalize');

async function scrapeRelianceDigital(query) {
  const url = `https://www.reliancedigital.in/search?q=${encodeURIComponent(query)}`;
  const html = await fetchRenderedHtml(url);
  const $ = cheerio.load(html);
  const products = [];

  $('.sp__product, .product-card, li').each((_, element) => {
    const card = $(element);
    const title = text(card.find('.sp__name, .product-card-title, p').first().text());
    const price = text(card.find('.sp__price, .price, .offer-price').first().text());
    const href = card.find('a').first().attr('href');
    if (!title || !price || !href) return;

    products.push(normalizeProduct({
      title,
      price,
      originalPrice: card.find('.sp__mrp, .mrp, .line-through').first().text(),
      discount: card.find('.sp__discount, .discount').first().text(),
      platform: 'Reliance Digital',
      image: card.find('img').first().attr('src') || card.find('img').first().attr('data-src'),
      link: absoluteUrl('https://www.reliancedigital.in', href),
      rating: card.find('.rating').first().text(),
      delivery: card.find('.availability, .delivery').first().text()
    }));
  });

  return products.slice(0, 8);
}

module.exports = scrapeRelianceDigital;
