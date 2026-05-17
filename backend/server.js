const express = require('express');
const cors = require('cors');
const helmet = require('helmet');
const morgan = require('morgan');
const env = require('./src/config/env');
const connectDatabase = require('./src/config/database');
const searchLimiter = require('./src/middleware/rateLimiter');
const { searchProducts } = require('./src/services/searchService');
const { closeBrowser } = require('./src/services/browser');

const app = express();

app.use(helmet());
app.use(cors({ origin: '*', methods: ['GET'] }));
app.use(express.json({ limit: '64kb' }));
app.use(morgan(env.nodeEnv === 'production' ? 'combined' : 'dev'));

app.get('/health', (_req, res) => {
  res.json({ status: 'ok', service: 'PriceHunt AI', timestamp: new Date().toISOString() });
});

app.get('/search', searchLimiter, async (req, res) => {
  const query = String(req.query.q || '').trim();
  if (query.length < 2) {
    return res.status(400).json({ error: 'Please provide a product name with at least 2 characters.' });
  }

  try {
    const results = await searchProducts(query);
    return res.json(results);
  } catch (error) {
    console.error('Search failed:', error);
    return res.status(500).json({ error: 'Unable to complete search right now. Please try again.' });
  }
});

app.use((_req, res) => {
  res.status(404).json({ error: 'Route not found' });
});

const server = app.listen(env.port, async () => {
  await connectDatabase();
  console.log(`PriceHunt AI backend running on http://localhost:${env.port}`);
});

async function shutdown() {
  console.log('Shutting down PriceHunt AI backend...');
  server.close(async () => {
    await closeBrowser();
    process.exit(0);
  });
}

process.on('SIGINT', shutdown);
process.on('SIGTERM', shutdown);

module.exports = app;
