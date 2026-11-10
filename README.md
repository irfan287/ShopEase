# ShopEase

ShopEase is an Android online-shopping app built as a proof of concept for the Capgemini Android Upskilling programme. It covers the full shopping flow, from browsing products to checkout and order tracking, and includes an AI shopping assistant powered by Google Gemini.

## Features

- **Login and Sign Up**: local accounts stored in Room (passwords are hashed), plus a demo account through the DummyJSON API
- **Home**: product grid, search, categories, promo banners and personalised "Recommended for you" products
- **Product details**: images, rating, price with discount, add to cart and wishlist
- **Cart**: change quantity, remove items, price summary with GST and shipping
- **Checkout**: delivery and billing address, coupon codes, payment method (simulated)
- **My Orders**: order history with a Placed → Shipped → Delivered timeline
- **Order notifications**: background status updates with WorkManager; tapping one opens My Orders
- **Wishlist**: save products and move them to the cart
- **Address book**: add, edit, delete and set a default address
- **Profile**: edit name, account details, logout
- **AI Shopping Assistant**: chat with Gemini about our real catalogue; works offline with a local keyword fallback; chat history is saved
- **Splash screen and app icon**

## Tech stack

| Area | Library |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM + Repository, single Activity |
| Navigation | Navigation Compose |
| Dependency injection | Hilt |
| Networking | Retrofit, OkHttp, Gson |
| Local database | Room |
| Session storage | DataStore |
| Async | Kotlin Coroutines, Flow |
| Background work | WorkManager |
| Images | Coil |
| AI | Google Gemini REST API |
| Testing | JUnit 4, MockK, kotlinx-coroutines-test |

UI (Compose screens)
│  observes StateFlow, sends user actions
▼
ViewModel (@HiltViewModel)
│  calls suspend functions / collects Flows
▼
Repository (interface + implementation)
│
├── Remote: Retrofit → DummyJSON API, Gemini API
└── Local:  Room DAOs, DataStore session

## Architecture

- Screens never talk to the database or network directly.
- Business rules (prices, GST, coupons, order status, recommendations) live in plain Kotlin objects, so they are easy to unit-test.
- Hilt provides every dependency, so tests can replace them with fakes.

## Project structure
com.shopease.app
├── data
│   ├── local        Room database, entities, DAOs, SessionManager
│   ├── model        Domain models and calculators (Cart, Coupon, OrderStatus, Recommender)
│   ├── remote       Retrofit services and DTOs (DummyJSON, Gemini)
│   └── repository   Repository interfaces and implementations
├── di               Hilt modules
├── notification     Order notifications and WorkManager worker
└── ui               Screens and ViewModels (home, detail, cart, checkout, orders, ...)

## Business rules

- **GST**: 18%, charged on the price after discount
- **Shipping**: ₹49 for orders below ₹999, otherwise free
- **Coupons**: `SHOPEASE10` (10% off, max ₹500), `FLAT100` (₹100 off on ₹999+), `FREESHIP` (free shipping)
- **Order status**: Shipped after 2 minutes, Delivered after 5 minutes (simulated)

## Setup

1. Clone the repository and open it in Android Studio.
2. Get a Gemini API key from Google AI Studio.
3. Add it to `local.properties` in the project root (this file is not committed to Git):
   Redirecting...
4. Sync Gradle and run the `app` configuration on an emulator or device (Android 8.0 / API 26 or higher).

Without a key, the app still works and the assistant uses the offline keyword fallback.

**Demo login:** tap "Use demo account" on the Login screen, or create your own account with Sign Up.

## Testing

- **76 unit tests**, all passing
- Covered: calculators and validators, repositories (Auth, Order, Wishlist, AI retry logic) and ViewModels (Login, Checkout, Assistant)
- Coverage: business logic (`data.model`) **86%**, repositories **57%** of lines. Compose UI is not covered by unit tests.

Run tests: right-click `com.shopease.app (test)` → **Run Tests**. For coverage, choose **Run with Coverage**.

## Security

- The Gemini API key is kept in `local.properties` and injected through `BuildConfig`; it is never committed.
- The Gemini HTTP client has no request logging, so the key is never printed to Logcat.
- Local passwords are stored as hashes, not plain text.

## Possible improvements

- Compose UI tests for the screens
- Real payment gateway and backend order service
- Push notifications from a server instead of simulated timings