# Campus Stay: system documentation

Dec 21, 2026 · @Reagan Odera

## 1. Introduction

Campus Stay is an Android app that lets university students find, compare, book and pay for rooms near their campus, and lets landlords list and manage those rooms. Version 1.0 runs end to end on Firebase and a Safaricom M-Pesa sandbox, and passed every test run on 21 December 2026.

### 1.1 Problem

Students around Moi University find rooms by walking around, asking friends and calling numbers on posters. Prices, distances and availability are hard to compare. Deposits are often paid in cash with no record. Landlords have no simple way to advertise free rooms or track requests.

### 1.2 Objectives

1. Let students browse rooms near campus without creating an account.
2. Show each room’s price, walking time to campus and amenities, on a list and on a live map.
3. Let students book a room or a paid viewing and pay by M-Pesa from inside the app.
4. Let students and landlords chat inside the app without sharing phone numbers.
5. Give landlords a separate mode to list rooms, accept or decline requests and see payouts.
6. Keep payment secrets off the phone and store every booking and payment online.

### 1.3 Scope

In scope for version 1.0: the Android app, Google sign-in, Cloud Firestore data, in-app chat, OpenStreetMap maps and M-Pesa Express (STK push) in the sandbox. Out of scope: an iPhone app, live M-Pesa money, SMS sign-in, photo uploads by landlords and Play Store publishing. These are listed in section 11.

### 1.4 Intended users

| User | What they do in the app |
| --- | --- |
| Student (guest) | Browses rooms, saves rooms, compares them, uses the map |
| Student (signed in) | Books, pays, books viewings, chats with landlords, sees bookings and receipts |
| Landlord | Lists rooms, handles booking and viewing requests, chats with students, tracks payouts |
| Administrator | Reviews new listings in the Firebase console before they go live |

## 2. System overview and features

The app has two modes that share one sign-in. Student mode is the default. Landlord mode replaces the whole bottom bar when a signed-in landlord taps the Landlord tab. Browsing and saving need no account; sign-in is asked for only when the user books, pays, chats, calls a landlord, opens bookings or payments, or lists a property.

### 2.1 Student mode (bottom bar: Home · Explore · Near me · Landlord · Profile)

| Screen | Features |
| --- | --- |
| Home | Greeting with the student’s first name, campus picker (Moi University, Main), search bar, three floating oval category cards with swipe and dots, Saved button (room count and price drops), Chats button (“2 NEW” when messages are unread, nothing otherwise) |
| Explore | Room list or map, quick filters (Under 5 min, Wi-Fi, Under 6k), sorted closest first, pull to refresh, live rooms from Firestore |
| Near me | Live OpenStreetMap with the phone’s GPS position, walking-time rings around campus, rooms as map pins, a warning when the user is over 3 km from campus |
| Room page | Photos and 360° tour button, verified badge, rating, walking time, amenities, landlord card (reply time, response rate), Book now, Chat, Call |
| Saved and Compare | Saved rooms with price-drop alerts, side-by-side comparison of chosen rooms |
| Booking | Book now (move-in date, 1 semester / 6 / 12 months, first month plus refundable deposit) or View first (preferred day from the next 7 days, morning / afternoon / evening, KES 500 viewing fee) |
| Payment | M-Pesa (prompt sent to the phone), card, or split with roommates; “Free cancellation within 48 hours.” |
| Confirmation | “You’re booked!” or “Viewing booked!” ticket with move-in, stay, amount, method and M-Pesa receipt |
| Chats | Chat list with unread counts, chat screen with quick replies and a call button |
| Profile | Sign-in or account details, My bookings, Payments and receipts, notifications switch, privacy, help, log out |

### 2.2 Landlord mode (bottom bar: Overview · Listings · + List · Requests · Payouts)

| Screen | Features |
| --- | --- |
| Overview | Occupancy, pending requests, earnings this month, “Switch to student” |
| Listings | The landlord’s rooms with status (in review, live, paused) and quick edits |
| + List | Four-step wizard: details, location, amenities, price; the listing goes to review |
| Requests | Booking and viewing requests with a detail page and Accept / Decline; a coral dot on the student Landlord tab when requests are pending |
| Payouts | Money available to withdraw, payout history, a withdraw sheet |

### 2.3 Brand

The app icon and splash screen use the Campus Stay logo: a purple graduation cap over a house, a green swoosh and a location pin, with the tagline “Find your space. Feel at home.” The in-app look is the dark “Midnight” theme with lime accents and the Inter font.

## 3. Requirements

Version 1.0 sets 15 functional and 9 non-functional requirements. Each one is tested in section 7 or 8; the ID in the last column of those sections points back here.

### 3.1 Functional requirements

| ID | Requirement |
| --- | --- |
| FR-01 | A guest can browse, search, filter and map rooms without an account |
| FR-02 | The app asks for sign-in only when the user books, pays, chats, calls, opens bookings or payments, or lists a property, then returns to that action |
| FR-03 | Users sign in with their Google account through Firebase Authentication |
| FR-04 | Each room shows price, walking time to campus, amenities, landlord details and photos |
| FR-05 | Near me shows the user’s live position and nearby rooms on a map |
| FR-06 | Users can save rooms, see price drops and compare rooms side by side |
| FR-07 | A student can book a room (move-in date and length of stay) or book a viewing (preferred day and time of day) |
| FR-08 | A student can pay by M-Pesa; the app sends a PIN prompt to the phone and shows the result |
| FR-09 | Every booking and payment is stored online and appears in My bookings and Payments |
| FR-10 | Students and landlords can chat in real time; Home shows the number of new messages |
| FR-11 | A landlord can switch to landlord mode and back |
| FR-12 | A landlord can list a room through a four-step wizard; new listings wait for review |
| FR-13 | A landlord can accept or decline booking and viewing requests |
| FR-14 | A landlord can see payouts and request a withdrawal |
| FR-15 | Phone numbers are checked as valid Kenyan mobile numbers before payment |

### 3.2 Non-functional requirements

| ID | Type | Requirement |
| --- | --- | --- |
| NFR-01 | Security | No payment secret (Daraja key, secret, passkey) or Firebase admin key is stored in the app or on GitHub |
| NFR-02 | Security | Only signed-in users can start a payment; each user can read only their own bookings, payments and chats |
| NFR-03 | Security | Payment results can be written only by the server, never by the app |
| NFR-04 | Performance | An M-Pesa result reaches the app within 30 seconds of the student entering the PIN |
| NFR-05 | Usability | A guest reaches a room’s page in 3 taps or fewer; text and buttons stay readable on the dark theme |
| NFR-06 | Compatibility | The app runs on Android 8.0 (API 26) and newer |
| NFR-07 | Reliability | Failed or cancelled payments show a clear message and can be retried; no booking is saved without a successful payment |
| NFR-08 | Cost | Version 1.0 runs on free tiers only: Firebase Spark, Render Free, OpenStreetMap |
| NFR-09 | Maintainability | The code is under version control on GitHub and has automated tests that can be re-run with one click |

## 4. System architecture and technology stack

Campus Stay is a mobile client backed by Firebase for sign-in and data, and by a small Node.js server that is the only part allowed to talk to Safaricom. The app reads and writes rooms, bookings and chats directly in Firestore, and asks the server to start each M-Pesa payment.

![System architecture: payment secrets stay on the server; the app never talks to Safaricom directly](images/architecture.png)

A payment goes app → server → Daraja → the student’s phone; Safaricom’s result comes back to the server, which writes it to Firestore, where the app is already listening.

### 4.1 Technology stack

| Layer | Technology | Version or plan |
| --- | --- | --- |
| Language and UI | Kotlin, Jetpack Compose, Material 3, Navigation Compose | Compose BOM 2026.02.01, Kotlin Compose plugin 2.2.10 |
| Build | Android Studio, Android Gradle Plugin | AGP 9.4.1; compileSdk and targetSdk 37; minSdk 26 |
| Fonts and images | Inter font, Coil image loading, Material icons | Coil 2.7 |
| Splash screen | AndroidX core-splashscreen | 1.0.1 |
| Maps and location | osmdroid (OpenStreetMap), Google Play services location | osmdroid 6.1.20, location 21.3.0 |
| Sign-in | Firebase Authentication, Android Credential Manager, Sign in with Google | Firebase BOM 34.0.0, Credential Manager 1.3.0, googleid 1.1.1 |
| Database | Cloud Firestore, region africa-south1 (Johannesburg) | Spark (free) plan |
| Payment server | Node.js 18+, Express, firebase-admin | Render web service, Free plan |
| Payments | Safaricom Daraja M-Pesa Express (STK push) | Sandbox, shortcode 174379 |
| Source control | Git, GitHub | github.com/stellah-g/Campus-Stay |

## 5. Design

Every screen was first shown as a preview, approved, and only then built in Android Studio. The design favours one clear action per screen, floating glass cards and sign-in only at the moment it is needed.

### 5.1 Visual design

| Element | Choice |
| --- | --- |
| Theme | “Midnight”: near-black background (#0B0C10), raised cards (#15171D), glass cards at 7% white with a 20% white edge |
| Accent colours | Lime #D4FF3A for main actions, coral #FF6A3D for alerts and Saved, sky #4DA3FF for Chats, M-Pesa green #00A651 |
| Type | Inter (regular, medium, semibold, bold) |
| Home | Three floating oval category cards (128 × 214 dp) that gently bob; the centre card is lime-edged; dots show position |
| Map | OpenStreetMap tiles darkened with a colour filter (invert, 180° hue turn, dim) so they match the theme while greens stay green |
| App icon and splash | The Campus Stay logo mark on white, on a dark splash background |
| Wording | “Free cancellation within 48 hours.” on every payment screen; landlord money shown as “Available to withdraw” |

### 5.2 Navigation

- Student bottom bar: Home, Explore, Near me (raised centre button), Landlord, Profile. Saved and Chats open from buttons on Home.
- Landlord bottom bar: Overview, Listings, + List, Requests, Payouts. “Switch to student” on Overview returns to the student bar. The choice is remembered on the phone.
- Protected actions open the sign-in screen with the reason (for example “Sign in to book this room”); after signing in, the app continues straight to that action.

### 5.3 Data model (Cloud Firestore)

| Collection | One document is | Key fields | Who can read | Who can write |
| --- | --- | --- | --- | --- |
| listings | A room | name, type, rent, roomsFree, area, amenities, photos, ownerId, status (review, live, paused) | Everyone | Create: owner as themselves; update and delete: owner only |
| bookings | A booking or viewing | listingId, studentId, ownerId, viewing, moveIn, months, slot, paid, ref, method, status | The student or the landlord on it | Create: the student; update: the student or landlord |
| chats | A conversation, id `<roomId>_<studentId>` | members, studentId, ownerId, listingName, last message, unread | Its members | Its members |
| chats/…/messages | One message | from, text, time | Chat members | Members, only as themselves |
| payments | One M-Pesa request, id = Safaricom’s CheckoutRequestID | studentId, phone, amount, paidAmount, reference, status, resultCode, resultMessage, receipt | The paying student | Server only (the app cannot write) |
| users | A user profile | name, role | The user | The user |

The rules above are published in Firebase and enforced on every request. New listings start with status “review” and appear to students only when set to “live”.

## 6. Implementation

The code lives in one Android Studio project, NewCAMPUSSTAY (package `com.campusstay.newcampusstay`), with the payment server in its `mpesa-server` folder. Everything is on GitHub at github.com/stellah-g/Campus-Stay.

### 6.1 Code structure

| Folder (under `app/src/main/java/com/campusstay/newcampusstay/`) | What it holds |
| --- | --- |
| `MainActivity.kt` | App start, splash screen, navigation graph, sign-in gate (`requireSignIn`), landlord-mode switch |
| `data/` | `SampleData` (rooms), `AppState` (signed-in user, saved rooms, chats, landlord data), `Cloud` (Firebase sign-in and Firestore reads and writes), `Mpesa` (calls the payment server and watches results), `Geo` (distances and walking minutes), `PhoneRules` (Kenyan number checks), `Landlord`, `Social` |
| `ui/home/` | Home screen, oval category cards, Saved and Chats buttons, landlord entry page |
| `ui/explore/`, `ui/property/` | Room list and map, room details page |
| `ui/nearme/` | OpenStreetMap screen with live GPS and walking rings |
| `ui/saved/`, `ui/chat/`, `ui/profile/` | Saved and Compare, chat list and chat screen, profile, bookings and payments |
| `ui/booking/` | Booking, Payment (M-Pesa, card, split) and Confirmation screens |
| `ui/landlord/` | Landlord mode: Overview, Listings, + List wizard, Requests, Payouts |
| `ui/auth/` | Sign-in screen and code screen |
| `ui/theme/`, `ui/components/`, `ui/navigation/` | Colours, Inter type, shared cards and buttons, both bottom bars |
| `mpesa-server/` | `server.js` (web endpoints), `daraja.js` (Safaricom calls), `test/` (server tests), README with set-up steps |

### 6.2 Sign-in flow

1. The user taps a protected action, such as Book now.
2. The app opens the sign-in screen with the reason, then Android’s Credential Manager shows the Google accounts on the phone.
3. The chosen Google account signs in to Firebase Authentication.
4. The app returns to the action and starts listening to that user’s bookings, chats and payments in Firestore.

Google sign-in only works for an app signed with a key whose SHA-1 fingerprint is registered in Firebase. The debug key’s fingerprints are registered (see section 9).

### 6.3 M-Pesa payment flow

1. The student enters a Safaricom number; the app checks it is a valid Kenyan mobile number.
2. The app sends `POST /mpesa/stk` to the server with the amount, room and the user’s Firebase ID token.
3. The server checks the token, then asks Daraja for an access token with the consumer key and secret.
4. The server sends the STK push, password = base64(shortcode + passkey + timestamp), and records a “pending” payment in Firestore.
5. Safaricom shows the PIN prompt on the student’s phone.
6. Safaricom calls `POST /mpesa/callback?secret=…`; the server checks the secret and writes paid or failed, the receipt and Safaricom’s message.
7. The app, listening to that payment document, shows “You’re booked!” or the reason it failed (for example “You cancelled the request”).

In the sandbox the server always asks M-Pesa for KES 1, whatever the booking total, so a test on a real phone can never take more than KES 1. Setting `DARAJA_ENV=production` sends the real amount.

### 6.4 Chats and maps

- A chat is created the first time a student messages a landlord about a room. Messages sync live through Firestore. The Home Chats button counts unread messages.
- Near me uses the phone’s fused location and draws the user, campus (Moi University main campus) and rooms on OpenStreetMap. Walking time is distance at walking pace; rooms more than 3 km away are flagged.

## 7. Functional testing

Every functional requirement was tested on 20–21 December 2026, except live chat between two separate accounts. Automated suites passed 25 of 25 tests; 19 of 20 manual end-to-end cases passed and one was not run.

### 7.1 Approach

- **Unit tests** check the app’s own logic (distances, booking totals, phone numbers, chats) without a phone.
- **Screen tests** draw real Compose screens on the Android emulator and tap them.
- **Server tests** check the M-Pesa server’s Daraja helpers.
- **End-to-end tests** were run by hand on the emulator against the real Firebase project and the Safaricom sandbox, checking results in the Firestore console and the Render logs.

### 7.2 Automated test results

| Suite | How it runs | Tests | Result | Last run |
| --- | --- | --- | --- | --- |
| App unit tests (`testDebugUnitTest`) | JUnit on the computer | 13: Geo 5, Booking 2, PhoneRules 3, Chat and Landlord 2, example 1 | 13 passed, 0 failed | 20 Dec 2026 |
| Screen tests (`connectedDebugAndroidTest`) | Compose UI tests on the Medium Phone emulator, Android API 37 | 6: five Campus Stay tests and one example | 6 passed, 0 failed, 35 s | 21 Dec 2026 |
| M-Pesa server tests (`npm test`) | Node.js test runner | 6: timestamp, password, phone numbers, callback parsing, KES 1 in sandbox | 6 passed, 0 failed | 21 Dec 2026 |

| Screen test | Checks that | Result |
| --- | --- | --- |
| `savedButtonShowsCountAndOpensSaved` | Saved button shows the room count and opens Saved | Pass |
| `chatsButtonShowsOnlyNewCountAndOpensChats` | Chats button shows “2 NEW” and opens the chats | Pass |
| `chatsButtonShowsNothingWhenNoNewMessages` | Chats button shows no line when nothing is new | Pass |
| `guestLandlordPageAsksToSignIn` | Landlord page asks a guest to sign in before listing | Pass |
| `signedInLandlordSeesDashboardButton` | Landlord page shows “Open dashboard” when signed in | Pass |

### 7.3 End-to-end test cases

| ID | Test | Steps | Expected | Actual | Req. | Result |
| --- | --- | --- | --- | --- | --- | --- |
| TC-01 | Browse as a guest | Open the app signed out; scroll Home, open Explore and Near me | Rooms, cards and map show; no sign-in asked | As expected | FR-01 | Pass |
| TC-02 | Sign-in only when acting | Signed out, tap Book now on a room | Sign-in screen opens with the reason, then returns to Booking | As expected | FR-02 | Pass |
| TC-03 | Google sign-in | Tap Google, pick the account | User created in Firebase Authentication; Home greets by first name | First run passed (20 Dec). On the new emulator (21 Dec) it failed until the new debug key’s SHA-1 was added to Firebase; then passed: “Good morning, Stellah” | FR-03 | Pass |
| TC-04 | Live rooms from Firestore | Open Explore while signed in | Rooms load from the listings collection | “6 rooms near Moi University” shown | FR-01, FR-04 | Pass |
| TC-05 | Room details | Open Campus View Shared | Photos, price, walking time, amenities, landlord card | KES 3,800/month, 2 min walk, 24/7 water, study room, landlord Ann Njeri | FR-04 | Pass |
| TC-06 | Live map | Open Near me | OpenStreetMap with location, campus and room pins | Map shows the “Moi University Main Campus” label at the campus point | FR-05 | Pass |
| TC-07 | Saved rooms | Tap Saved on Home | Saved page with rooms and price drops | “4 rooms · 1 price drop”, Saved page opens | FR-06 | Pass |
| TC-08 | Chats with new-message count | Signed in, look at Home, tap Chats | Shows “2 NEW”; tapping opens the chat list | “2 NEW” shown; list opened with James Kiprop (2 unread) | FR-10 | Pass |
| TC-09 | Book a room | Book now → 5 Jan 2027, 1 semester → pay | Booking stored in Firestore and shown on the ticket | Booking saved: Campus View Shared, 4 months, KES 7,600, ref CSGAFAU6N2 | FR-07, FR-09 | Pass |
| TC-10 | Split payment | Payment → Split with roommates | Ticket shows the student’s share of the total | After a fix, ticket reads “You paid X of Y” | FR-08 | Pass |
| TC-11 | Payment with wrong Daraja keys (negative) | Pay while the server held keys not from a Daraja app | Clear error, nothing charged, retry possible | App showed “Daraja auth failed (400)” and a Close button; fixed by creating a sandbox app | FR-08 | Pass |
| TC-12 | Payment cancelled on the phone | Pay to 0759 283 751, press Cancel on the PIN prompt | Payment saved as failed with Safaricom’s reason; app returns to Payment | Firestore: status failed, code 1032, “Request Cancelled by user.” | FR-08 | Pass |
| TC-13 | Payment completed | Pay to 0796 233 316, enter PIN | Payment saved as paid with receipt; “You’re booked!” | Firestore: status paid, code 0, receipt ULLN26QCIV, KES 1 charged, confirmed 10 s after request | FR-08, FR-09 | Pass |
| TC-14 | Book a viewing | Book now → View first | Next 7 days, Morning/Afternoon/Evening, KES 500 | Tue 22 Dec onwards shown, KES 500, note about confirming in Chats (payment step not repeated) | FR-07 | Pass |
| TC-15 | Landlord mode | Signed in, tap Landlord → Overview → Switch to student | Bottom bar changes both ways | As expected | FR-11 | Pass |
| TC-16 | List a property | Landlord → + List → four steps | Listing created with status “review” | As expected | FR-12 | Pass |
| TC-17 | Accept a request | Landlord → Requests → open → Accept | Request marked accepted | As expected | FR-13 | Pass |
| TC-18 | Withdraw payouts | Landlord → Payouts → Withdraw | Withdraw sheet with available amount | As expected | FR-14 | Pass |
| TC-19 | Icon and splash | Install the APK, open the app | Campus Stay logo as icon and on splash | Logo shown in the phone’s dock and on splash | — | Pass |
| TC-20 | Chat between two accounts | Student on one phone, landlord on another, exchange messages | Messages appear on both phones | Not run yet; needs a second Google account | FR-10 | Not run |

The M-Pesa tests (TC-11 to TC-13) used Safaricom’s sandbox paybill 174379. Both phone tests reached the real phones’ PIN prompts, and the completed one took KES 1.

## 8. Non-functional testing

Eight of the nine non-functional requirements were met in testing; compatibility is confirmed only on Android API 37. A successful M-Pesa payment was confirmed in the app 10 seconds after the request, inside the 30-second target.

| ID | Quality | How it was tested | Result | Status |
| --- | --- | --- | --- | --- |
| NFR-01 | Security: secrets | Checked the 96 files uploaded to GitHub for keys; Daraja key, secret and passkey and the Firebase admin key were entered only in Render’s environment settings; `.gitignore` blocks `.env` and service-account files | No secret in the app or the repository; the app holds only the server’s web address | Pass |
| NFR-02 | Security: access | Firestore rules published and read back; server code checks the Firebase ID token before every payment | Users read only their own bookings, payments and chats; a request without a valid token gets “Please sign in again” (401). Not tested with a forged token | Pass |
| NFR-03 | Security: payment integrity | Firestore rule `payments: write false`; callback must carry the random `CALLBACK_SECRET`; sandbox charge fixed at KES 1 | Only the server wrote payment results; test payment charged KES 1 while the booking showed KES 7,600; server test confirms the KES 1 rule | Pass |
| NFR-04 | Performance | Timed from Firestore timestamps | Completed payment: request 12:44:07, paid 12:44:17 (10 s). On Render’s free plan the first request after a quiet spell can take about 50 s while the server wakes | Pass |
| NFR-05 | Usability | Every screen previewed and approved before building; Home simplified after feedback | Guest reaches a room page in 2 taps (Explore → room); sign-in asked only at the action; no formal user study yet | Pass |
| NFR-06 | Compatibility | Built with minSdk 26; run on the Medium Phone emulator, Android API 37 (1080 × 2400, 420 dpi) | Works on API 37. Not yet run on older Android versions or on a physical phone | Not run |
| NFR-07 | Reliability | Wrong keys, a cancelled PIN prompt and a completed payment run in a row (TC-11 to TC-13) | Each failure showed a clear message and allowed a retry; the retry after the cancel succeeded; no booking saved for the failed attempts | Pass |
| NFR-08 | Cost | Checked each service’s plan | Firebase Spark, Render Free ($0/month), OpenStreetMap, Daraja sandbox: KES 0 running cost | Pass |
| NFR-09 | Maintainability | Version control and repeatable tests | Code on GitHub (5 commits on 21 Dec); Android Studio buttons “Unit tests”, “Screen tests” and “Build APK” re-run each check in one click | Pass |

Other measurements from the same runs: the debug APK is 26 MB, a fresh install on the emulator took 7.5 s, and Firestore data is stored in africa-south1 (Johannesburg), the closest region to Kenya.

## 9. Deployment, installation and configuration

The app is installed from an APK file; the M-Pesa server runs on Render’s free plan at campus-stay-mpesa.onrender.com and redeploys from GitHub.

### 9.1 Installing the app on a phone

1. Uninstall any older Campus Stay.
2. Download **Campus Stay.apk** (26 MB) to the phone and tap it.
3. Allow installing from that source when Android asks, then tap Install. If Play Protect warns, choose More details → Install anyway.
4. Open the app and allow location for Near me.

### 9.2 Building from the source code

1. Clone github.com/stellah-g/Campus-Stay and open it in Android Studio.
2. Keep `app/google-services.json` in place; without it the app runs on built-in sample data.
3. Choose **Build APK** in the run menu and press ▶. The file appears in `app/build/outputs/apk/debug/app-debug.apk`.
4. To run the tests, choose **Unit tests** or **Screen tests** (needs the emulator running) and press ▶.

### 9.3 Firebase settings

| Setting | Value |
| --- | --- |
| Project | campus-stay-187f0 (Spark plan) |
| Android app id | com.campusstay.newcampusstay |
| Sign-in providers | Google (on); Phone (off, needs the Blaze plan for real SMS) |
| Registered SHA-1 fingerprints | B6:C9:4F:…:DD:F2 (first debug key) and 29:BB:88:…:29:55 (current debug key, 21 Dec 2026) |
| Firestore | africa-south1, production mode, rules as in section 5.3 |

A build signed with a different key, such as a future Play Store release key, needs its SHA-1 added before Google sign-in will work.

### 9.4 M-Pesa server settings (Render → campus-stay-mpesa → Environment)

| Variable | Purpose | Where the value comes from |
| --- | --- | --- |
| `DARAJA_ENV` | `sandbox` now; `production` when going live | Set by hand |
| `DARAJA_CONSUMER_KEY`, `DARAJA_CONSUMER_SECRET` | Daraja access | Daraja portal → My Apps → Campus Stay (sandbox app) |
| `DARAJA_PASSKEY` | STK push password | Safaricom’s public sandbox passkey for shortcode 174379 |
| `PUBLIC_URL` | Address Safaricom calls back | https://campus-stay-mpesa.onrender.com |
| `CALLBACK_SECRET` | Proves a callback came from our request | Random value generated by Render |
| `FIREBASE_SERVICE_ACCOUNT` | Lets the server write payments | Firebase → Project settings → Service accounts → Generate new private key |

The app finds the server through `app/src/main/res/values/mpesa.xml`; an empty value switches the app back to demo payments. After a server code change: push to GitHub, then Render → Manual Deploy → Deploy latest commit.

## 10. User guide

A student finds, books and pays for a room in seven steps; a landlord lists one in four.

### 10.1 Students

1. **Find a room.** Swipe the oval cards on Home and tap one, search, or open Explore. Use the quick filters, or switch Explore to the map.
2. **See what is close.** Open Near me to see rooms around you and around campus, with walking rings.
3. **Save and compare.** Tap ♡ on a room to save it. Open Saved from Home, then Compare to see rooms side by side.
4. **Book.** On a room, tap Book now. Pick a move-in date and how long you will stay, or choose View first and pick a day and a time of day.
5. **Pay.** Choose M-Pesa, enter your Safaricom number, tap Pay, and enter your PIN on the prompt that appears on your phone. Free cancellation within 48 hours.
6. **Keep track.** Your ticket shows the M-Pesa receipt. Profile → My bookings and Payments keep every booking and receipt.
7. **Talk to the landlord.** Tap Chat on a room or the Chats button on Home. “2 NEW” means two unread messages.

### 10.2 Landlords

1. Sign in and tap **Landlord**, then **Open dashboard**. The bottom bar changes to landlord mode.
2. **+ List** adds a room in four steps. It goes live after review.
3. **Requests** shows new bookings and viewings. Open one and tap Accept or Decline. For a viewing, agree the exact time with the student in Chats.
4. **Listings** lets you edit or pause a room. **Payouts** shows what is available to withdraw.
5. **Switch to student** on Overview takes you back to student mode.

## 11. Known limitations and future work

Version 1.0 runs only on test payments and free plans; going live is planned for a later phase.

| Area | Limitation now | Planned step |
| --- | --- | --- |
| Payments | Safaricom sandbox only; every payment is KES 1 | Get a business paybill or till, complete Daraja Go Live, set the live key, secret and passkey and `DARAJA_ENV=production` on Render |
| Sign-in | Google only | Turn on SMS sign-in after moving Firebase to the Blaze plan (pay per text) |
| Landlord photos | Listings use sample photos | Add photo upload (Cloud Storage needs the Blaze plan) |
| Server speed | Render’s free server sleeps when idle; the first payment after a pause can take about 50 s | Move to a paid Render instance or keep it awake once there is real traffic |
| Viewings | The landlord confirms the exact time by chat | Landlord-set viewing times, reminders and multi-room viewings, if users ask for them |
| Distribution | Debug APK shared by file | Release signing key (and its SHA-1 in Firebase), Play Store listing, $25 developer fee |
| Testing | Two-account chat (TC-20), older Android versions and physical phones not yet tested | Run these before a public release |
| Campuses | Moi University main campus only | Add more campuses to the campus picker |

## 12. Conclusion

Campus Stay 1.0 meets its objectives: students can browse, book and pay by M-Pesa, landlords can manage rooms and requests, and every booking and payment is stored online. All 25 automated tests and 19 of 20 end-to-end cases passed, including a real sandbox payment with receipt ULLN26QCIV. Going live needs only a business paybill and new server settings, not app changes.

## Appendix A. Defects found and fixed during testing

| Date | Defect | Cause | Fix |
| --- | --- | --- | --- |
| 21 Dec 2026 | Payment failed with “Daraja auth failed (400)” | Render held keys that did not come from a Daraja app | Created the Campus Stay sandbox app; entered its key and secret and the sandbox passkey |
| 21 Dec 2026 | Google sign-in failed on the new emulator and would fail on phones with that build | The PC’s debug signing key was re-created, so its SHA-1 was unknown to Firebase | Added the new SHA-1 (29:BB:88:…:29:55) in Firebase |
| 21 Dec 2026 | Test-only APK would not install on phones | Android Studio’s run button marks its APK test-only | Added a “Build APK” run option that builds a normal APK |
| 21 Dec 2026 | Viewing times offered slots the landlord never set | Four fixed slots were built into the app | Student now picks a preferred day and time of day; landlord confirms in Chats |
| 21 Dec 2026 | A sandbox test could request the full KES 7,600 from a real phone | The server sent the booking total in the sandbox | Server sends KES 1 whenever `DARAJA_ENV` is not `production` |
| 20 Dec 2026 | Split payment ticket showed the full amount | Ticket read the total, not the student’s share | Booking keeps the amount paid; ticket shows “You paid X of Y” |
| 20 Dec 2026 | Map greens turned purple in the dark theme | Colour inversion also flipped hues | Added a 180° hue turn after inverting |

## Appendix B. Test commands

| What | In Android Studio | Command line |
| --- | --- | --- |
| App unit tests | Run menu → Unit tests → ▶ | `./gradlew :app:testDebugUnitTest` |
| Screen tests (emulator running) | Run menu → Screen tests → ▶ | `./gradlew :app:connectedDebugAndroidTest` |
| Installable APK | Run menu → Build APK → ▶ | `./gradlew :app:assembleDebug` |
| M-Pesa server tests | — | `cd mpesa-server && npm test` |
