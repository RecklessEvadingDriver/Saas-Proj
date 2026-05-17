function text(value) {
  return (value || '').replace(/\s+/g, ' ').trim();
}

function absoluteUrl(base, href) {
  if (!href) return '';
  try {
    return new URL(href, base).toString();
  } catch {
    return href;
  }
}

function cleanPrice(value) {
  const cleaned = text(value).replace(/[^0-9.]/g, '');
  if (!cleaned) return '';
  const number = Number.parseFloat(cleaned);
  return Number.isFinite(number) ? number : '';
}

function priceLabel(value) {
  const number = typeof value === 'number' ? value : cleanPrice(value);
  if (!number) return '';
  return `₹${number.toLocaleString('en-IN', { maximumFractionDigits: 0 })}`;
}

function discountPercent(price, originalPrice, explicitDiscount = '') {
  const explicit = text(explicitDiscount);
  if (explicit) return explicit;
  if (!price || !originalPrice || originalPrice <= price) return '';
  return `${Math.round(((originalPrice - price) / originalPrice) * 100)}% off`;
}

function normalizeProduct(product) {
  const numericPrice = cleanPrice(product.price);
  const numericOriginalPrice = cleanPrice(product.originalPrice);
  return {
    title: text(product.title),
    price: priceLabel(numericPrice),
    priceValue: numericPrice || null,
    originalPrice: priceLabel(numericOriginalPrice),
    discount: discountPercent(numericPrice, numericOriginalPrice, product.discount),
    platform: text(product.platform),
    image: product.image || '',
    link: product.link || '',
    rating: text(product.rating),
    delivery: text(product.delivery || 'Check delivery on store'),
    isBestDeal: false
  };
}

module.exports = { text, absoluteUrl, cleanPrice, normalizeProduct };
