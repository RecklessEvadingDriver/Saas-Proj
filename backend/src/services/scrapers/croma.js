const cheerio = require('cheerio');
const { fetchRenderedHtml } = require('../browser');
const { absoluteUrl, text, normalizeProduct } = require('../../utils/normalize');

async function scrapeCroma(query) {
  const url = `https://www.croma.com/searchB?q=${encodeURIComponent(query)}%3Arelevance&text=${encodeURIComponent(query)}`;
  const html = await fetchRenderedHtml(url);
  const $ = cheerio.load(html);
  const products = [];

  $('.product-item, .cp-product, li.product-item').each((_, element) => {
    const card = $(element);
    const title = text(card.find('.product-title, h3, .product-name').first().text());
    const price = text(card.find('.amount, .new-price, .pdpPrice').first().text());
    const href = card.find('a').first().attr('href');
    if (!title || !price || !href) return;

    products.push(normalizeProduct({
      title,
      price,
      originalPrice: card.find('.old-price, .strike-through, .mrp').first().text(),
      discount: card.find('.discount, .offer').first().text(),
      platform: 'Croma',
      image: card.find('img').first().attr('src') || card.find('img').first().attr('data-src'),
      link: absoluteUrl('https://www.croma.com', href),
      rating: card.find('.rating, .rating-text').first().text(),
      delivery: card.find('.delivery, .stock').first().text()
    }));
  });

  return products.slice(0, 8);
}

module.exports = scrapeCroma;
