// Safaricom Daraja (M-Pesa Express / STK push) helpers. No secrets live in the app:
// the consumer key, secret and passkey stay on this server.
const BASE = process.env.DARAJA_ENV === 'production'
  ? 'https://api.safaricom.co.ke'
  : 'https://sandbox.safaricom.co.ke';

/** yyyyMMddHHmmss in Kenyan time, as Daraja expects. */
function timestamp(date = new Date()) {
  const eat = new Date(date.getTime() + 3 * 60 * 60 * 1000);
  const p = (n) => String(n).padStart(2, '0');
  return `${eat.getUTCFullYear()}${p(eat.getUTCMonth() + 1)}${p(eat.getUTCDate())}${p(eat.getUTCHours())}${p(eat.getUTCMinutes())}${p(eat.getUTCSeconds())}`;
}

/** Base64(shortcode + passkey + timestamp). */
function password(shortcode, passkey, ts) {
  return Buffer.from(`${shortcode}${passkey}${ts}`).toString('base64');
}

/** 0712345678, 712345678, +254712345678 -> 254712345678; null if not a Kenyan mobile number. */
function normalizePhone(input) {
  const d = String(input || '').replace(/\D/g, '');
  let n = d;
  if (n.startsWith('0')) n = '254' + n.slice(1);
  else if (n.length === 9) n = '254' + n;
  return /^254[17]\d{8}$/.test(n) ? n : null;
}

/**
 * What is actually sent to M-Pesa. In the sandbox every test payment is KES 1, so a test
 * on a real phone can never take more than KES 1 even if Safaricom deducts it by mistake.
 * In production the real amount is sent.
 */
function chargeAmount(amount, env = process.env.DARAJA_ENV) {
  return env === 'production' ? Math.round(amount) : 1;
}

let cached = { token: null, expires: 0 };
async function accessToken() {
  if (cached.token && Date.now() < cached.expires) return cached.token;
  const auth = Buffer.from(`${process.env.DARAJA_CONSUMER_KEY}:${process.env.DARAJA_CONSUMER_SECRET}`).toString('base64');
  const res = await fetch(`${BASE}/oauth/v1/generate?grant_type=client_credentials`, { headers: { Authorization: `Basic ${auth}` } });
  if (!res.ok) throw new Error(`Daraja auth failed (${res.status})`);
  const body = await res.json();
  cached = { token: body.access_token, expires: Date.now() + (Number(body.expires_in || 3599) - 60) * 1000 };
  return cached.token;
}

async function stkPush({ phone, amount, reference, description }) {
  const shortcode = process.env.DARAJA_SHORTCODE || '174379'; // Safaricom's public sandbox shortcode
  const ts = timestamp();
  const res = await fetch(`${BASE}/mpesa/stkpush/v1/processrequest`, {
    method: 'POST',
    headers: { Authorization: `Bearer ${await accessToken()}`, 'Content-Type': 'application/json' },
    body: JSON.stringify({
      BusinessShortCode: shortcode,
      Password: password(shortcode, process.env.DARAJA_PASSKEY, ts),
      Timestamp: ts,
      TransactionType: process.env.DARAJA_TYPE || 'CustomerPayBillOnline',
      Amount: chargeAmount(amount),
      PartyA: phone,
      PartyB: shortcode,
      PhoneNumber: phone,
      CallBackURL: `${process.env.PUBLIC_URL}/mpesa/callback?secret=${encodeURIComponent(process.env.CALLBACK_SECRET || '')}`,
      AccountReference: String(reference).slice(0, 12),
      TransactionDesc: String(description || 'Campus Stay').slice(0, 13),
    }),
  });
  const body = await res.json().catch(() => ({}));
  if (!res.ok || body.ResponseCode !== '0') throw new Error(body.errorMessage || body.ResponseDescription || `STK push failed (${res.status})`);
  return body; // { CheckoutRequestID, MerchantRequestID, CustomerMessage, ... }
}

/** Turns Daraja's callback body into { id, ok, code, message, receipt, amount, phone }. */
function parseCallback(body) {
  const cb = body && body.Body && body.Body.stkCallback;
  if (!cb) return null;
  const items = Object.fromEntries((cb.CallbackMetadata?.Item || []).map((i) => [i.Name, i.Value]));
  return {
    id: cb.CheckoutRequestID,
    ok: cb.ResultCode === 0,
    code: cb.ResultCode,
    message: cb.ResultDesc,
    receipt: items.MpesaReceiptNumber || null,
    amount: items.Amount || null,
    phone: items.PhoneNumber ? String(items.PhoneNumber) : null,
  };
}

module.exports = { timestamp, password, normalizePhone, stkPush, parseCallback, BASE, chargeAmount };
