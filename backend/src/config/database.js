const mongoose = require('mongoose');
const env = require('./env');

async function connectDatabase() {
  try {
    await mongoose.connect(env.mongoUri, {
      serverSelectionTimeoutMS: 5000,
      autoIndex: true
    });
    console.log('MongoDB connected');
  } catch (error) {
    console.warn('MongoDB connection failed; search API still works without persistence:', error.message);
  }
}

module.exports = connectDatabase;
