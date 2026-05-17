const mongoose = require('mongoose');

const SearchLogSchema = new mongoose.Schema(
  {
    query: { type: String, required: true, trim: true, index: true },
    resultCount: { type: Number, default: 0 },
    platforms: [{ type: String }]
  },
  { timestamps: true }
);

module.exports = mongoose.model('SearchLog', SearchLogSchema);
