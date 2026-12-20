# Campus Stay M-Pesa server

Starts M-Pesa STK pushes through Safaricom Daraja and writes the result to Firestore
(`payments/{CheckoutRequestID}`), which the app watches. Keys and secrets stay here, never in the app.

## 1. Get Daraja sandbox keys (free)
1. Sign up at https://developer.safaricom.co.ke and create an app with **M-Pesa Express (Lipa Na M-Pesa Online)**.
2. Copy the app's **Consumer Key** and **Consumer Secret**.
3. On the **Test credentials** page, copy the **Lipa Na M-Pesa passkey**. The sandbox shortcode is `174379`.

## 2. Get a Firebase service account
Firebase console > Campus Stay > Project settings > **Service accounts** > **Generate new private key**.
Keep the JSON file private: it gives full access to the database.

## 3. Deploy (free options)
Any Node 18+ host works. On Render (free web service): connect the repo, build `npm install`, start `npm start`.
Set these environment variables:

| Name | Value |
|---|---|
| `DARAJA_ENV` | `sandbox` (later `production`) |
| `DARAJA_CONSUMER_KEY` / `DARAJA_CONSUMER_SECRET` | from step 1 |
| `DARAJA_PASSKEY` | from step 1 |
| `DARAJA_SHORTCODE` | `174379` in sandbox; your paybill/till when live |
| `DARAJA_TYPE` | `CustomerPayBillOnline` (paybill) or `CustomerBuyGoodsOnline` (till) |
| `PUBLIC_URL` | the server's https address, e.g. `https://campus-stay-mpesa.onrender.com` |
| `CALLBACK_SECRET` | any long random text |
| `FIREBASE_SERVICE_ACCOUNT` | the whole JSON from step 2, on one line |

Free hosts sleep when idle, so the first payment after a quiet spell can take ~30 seconds.

## 4. Point the app at it
Put the server address in `app/src/main/res/values/mpesa.xml` (`mpesa_server_url`) and rebuild.

## Going live
Needs a registered business **paybill or till**, then Daraja's **Go Live** process. Change
`DARAJA_ENV`, `DARAJA_SHORTCODE`, `DARAJA_TYPE` and the passkey. No app change is needed.

## Tests
`npm test` checks the timestamp, password, phone-number and callback handling.
