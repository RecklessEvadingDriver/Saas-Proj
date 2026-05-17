const cheerio = require('cheerio');
const { fetchHtml } = require('../../utils/httpClient');
const { absoluteUrl, text, normalizeProduct } = require('../../utils/normalize');

async function scrapeFlipkart(query) {
  const url = `https://www.flipkart.com/search?q=${encodeURIComponent(query)}`;
  const html = await fetchHtml(url);
  const $ = cheerio.load(html);
  const products = [];

  const selectors = '._1AtVbE, .slAVV4, .tUxRFH, div[data-id]';
  $(selectors).each((_, element) => {
    const card = $(element);
    const title = text(card.find('._4rR01T, .KzDlHZ, .s1Q9rs, .wjcEIp').first().text());
    const price = text(card.find('._30jeq3, .Nx9bqj').first().text());
    const href = card.find('a').first().attr('href');
    if (!title || !price || !href) return;

    products.push(normalizeProduct({
      title,
      price,
      originalPrice: card.find('._3I9_wc, .yRaY8j').first().text(),
      discount: card.find('._3Ay6Sb span, .UkUFwK span').first().text(),
      platform: 'Flipkart',
      image: card.find('img').first().attr('src'),
      link: absoluteUrl('https://www.flipkart.com', href),
      rating: card.find('._3LWZlK, .XQDdHH').first().text(),
      delivery: card.find('._2Tpdn3, .yiggsN').first().text()
    }));
  });

  return products.slice(0, 8);
}

module.exports = scrapeFlipkart;
