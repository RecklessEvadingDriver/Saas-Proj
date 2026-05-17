const dotenv = require('dotenv');

dotenv.config();

const env = {
  port: Number(process.env.PORT || 5000),
  nodeEnv: process.env.NODE_ENV || 'development',
  mongoUri: process.env.MONGODB_URI || 'mongodb://127.0.0.1:27017/pricehunt_ai',
  cacheTtlSeconds: Number(process.env.CACHE_TTL_SECONDS || 900),
  requestTimeoutMs: Number(process.env.REQUEST_TIMEOUT_MS || 15000),
  rateLimitWindowMs: Number(process.env.RATE_LIMIT_WINDOW_MS || 60000),
  rateLimitMax: Number(process.env.RATE_LIMIT_MAX || 45)
};

module.exports = env;
