# Campus Stay

An Android app (Kotlin + Jetpack Compose) that helps students find rooms and houses near their campus, starting with Moi University.

## Features
- **Browse without an account:** Home with category cards, Explore (list and map), live **Near me** map on OpenStreetMap with walking rings, Saved rooms with price-drop alerts and Compare.
- **Sign in only to act:** booking, paying, chatting or listing a property. Google sign-in through Firebase Authentication (phone sign-in ready once enabled).
- **Booking flow:** dates and length of stay or a KES 500 viewing, M-Pesa / card / split-with-roommates payment, confirmation ticket. Free cancellation within 48 hours.
- **Landlord mode:** overview, listings and verification, 4-step "List a property" wizard, booking requests with Accept/Decline, chats, payouts.
- **Live data:** listings, bookings and chats in Cloud Firestore, shared between phones.

## Project layout
- `app/` — the Android app.
- `mpesa-server/` — small Node.js server for M-Pesa STK push (Safaricom Daraja) that records results in Firestore. See its README to deploy.

## Building
Open in Android Studio and run. `app/google-services.json` connects the app to the Campus Stay Firebase project; without it the app falls back to built-in sample data.

## Tests
- App unit tests: `./gradlew :app:testDebugUnitTest`
- Screen tests (emulator): `./gradlew :app:connectedDebugAndroidTest`
- Server tests: `cd mpesa-server && npm test`
