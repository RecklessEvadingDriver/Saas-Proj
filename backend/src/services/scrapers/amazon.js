const cheerio = require('cheerio');
const { fetchHtml } = require('../../utils/httpClient');
const { absoluteUrl, text, normalizeProduct } = require('../../utils/normalize');

async function scrapeAmazon(query) {
  const url = `https://www.amazon.in/s?k=${encodeURIComponent(query)}`;
  const html = await fetchHtml(url);
  const $ = cheerio.load(html);
  const products = [];

  $('[data-component-type="s-search-result"]').each((_, element) => {
    const card = $(element);
    const title = text(card.find('h2 span').first().text());
    const price = text(card.find('.a-price .a-offscreen').first().text());
    const link = absoluteUrl('https://www.amazon.in', card.find('a.a-link-normal.s-no-outline').attr('href') || card.find('h2 a').attr('href'));
    if (!title || !price || !link) return;

    products.push(normalizeProduct({
      title,
      price,
      originalPrice: card.find('.a-price.a-text-price .a-offscreen').first().text(),
      discount: card.find('.s-coupon-unclipped, .savingsPercentage').first().text(),
      platform: 'Amazon India',
      image: card.find('img.s-image').attr('src'),
      link,
      rating: card.find('.a-icon-alt').first().text(),
      delivery: card.find('[aria-label*="delivery"], .a-color-base.a-text-bold').first().text()
    }));
  });

  return products.slice(0, 8);
}

module.exports = scrapeAmazon;
