# PriceHunt AI

PriceHunt AI is a production-ready Android price-comparison application backed by a Node.js scraping API. It searches live public storefront pages for Amazon India, Flipkart, Croma, and Reliance Digital, normalizes prices, sorts by lowest price, and highlights the best deal.

> Scraping reliability depends on each retailer's current markup and anti-bot controls. The backend includes retries, rotating user agents, caching, rate limiting, Playwright rendering for JavaScript-heavy stores, and defensive parsing.

## Folder Structure

```text
backend/                  Node.js + Express + MongoDB search API
  server.js
  src/config/             environment, cache, database
  src/middleware/         rate limiter
  src/models/             MongoDB search log model
  src/services/           search service, Playwright browser, store scrapers
  src/utils/              HTTP and normalization helpers
android/                  Kotlin Android app
  app/src/main/java/      MVVM app code, Room, Retrofit, UI, adapters
  app/src/main/res/       XML layouts, themes, drawables, menu
```

## Backend Setup

1. Install Node.js 20+ and MongoDB.
2. Start MongoDB locally or provide a MongoDB Atlas connection string.
3. Install dependencies and configure environment variables:

```bash
cd backend
cp .env.example .env
npm install
npm run playwright:install
```

4. Edit `.env` if needed:

```env
PORT=5000
MONGODB_URI=mongodb://127.0.0.1:27017/pricehunt_ai
CACHE_TTL_SECONDS=900
RATE_LIMIT_MAX=45
```

5. Run the API:

```bash
npm start
```

6. Test the API:

```bash
curl "http://localhost:5000/search?q=iphone%2015"
```

### API Response

`GET /search?q=productname` returns a JSON array sorted by lowest price:

```json
[
  {
    "title": "Product title",
    "price": "₹50,000",
    "originalPrice": "₹60,000",
    "discount": "17% off",
    "platform": "Amazon India",
    "image": "https://...",
    "link": "https://...",
    "rating": "4.3 out of 5 stars",
    "delivery": "Check delivery on store",
    "isBestDeal": true
  }
]
```

## Android Setup

1. Open the `android/` folder in Android Studio.
2. Ensure Android SDK 35 is installed.
3. Start the backend on your development machine.
4. For the Android emulator, the default API URL is `http://10.0.2.2:5000/` in `android/app/build.gradle`.
5. For a physical phone, replace `BASE_URL` with your computer LAN IP, for example:

```gradle
buildConfigField 'String', 'BASE_URL', '"http://192.168.1.20:5000/"'
```

6. Build and run:

```bash
cd android
gradle assembleDebug
```

The debug APK will be generated at `android/app/build/outputs/apk/debug/app-debug.apk`.

## Android Features

- Kotlin MVVM architecture
- Material Design 3-compatible dark UI
- Retrofit + coroutines for API calls
- RecyclerView product cards
- Room search history and wishlist storage
- Glide product image loading
- Chrome Custom Tabs for Buy Now links
- Pull-to-refresh search
- Shimmer loading animation
- Voice search
- Share and copy product links
- Lowest price / best deal badge
- Lightweight price comparison chart

## Backend Features

- Express API with CORS and Helmet
- Axios + Cheerio static scraping
- Playwright rendering for JavaScript-heavy Croma and Reliance Digital pages
- MongoDB search logging
- In-memory response caching
- Rate limiting
- Retry logic
- User-agent rotation and anti-block headers
- Price normalization and best-deal sorting
