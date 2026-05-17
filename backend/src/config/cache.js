const NodeCache = require('node-cache');
const env = require('./env');

const cache = new NodeCache({
  stdTTL: env.cacheTtlSeconds,
  checkperiod: Math.max(60, Math.floor(env.cacheTtlSeconds / 2)),
  useClones: false
});

module.exports = cache;
