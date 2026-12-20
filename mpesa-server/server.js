// Campus Stay M-Pesa server.
//   POST /mpesa/stk       (app)    -> starts an STK push for a signed-in student
//   POST /mpesa/callback  (Daraja) -> records the result in Firestore: payments/{CheckoutRequestID}
// The app watches that payments document and moves on when status becomes "paid" or "failed".
const express = require('express');
const admin = require('firebase-admin');
const { stkPush, parseCallback, normalizePhone } = require('./daraja');

// FIREBASE_SERVICE_ACCOUNT = the service-account JSON (Firebase console > Project settings > Service accounts).
admin.initializeApp({ credential: admin.credential.cert(JSON.parse(process.env.FIREBASE_SERVICE_ACCOUNT)) });
const db = admin.firestore();
const app = express();
app.use(express.json({ limit: '100kb' }));

app.get('/', (_req, res) => res.send('Campus Stay M-Pesa server is running.'));

app.post('/mpesa/stk', async (req, res) => {
  try {
    // Only signed-in Campus Stay users can start a payment.
    const idToken = (req.get('Authorization') || '').replace(/^Bearer /, '');
    const user = await admin.auth().verifyIdToken(idToken).catch(() => null);
    if (!user) return res.status(401).json({ error: 'Please sign in again.' });

    const phone = normalizePhone(req.body.phone);
    const amount = Number(req.body.amount);
    if (!phone) return res.status(400).json({ error: 'Enter a Safaricom number like 0712 345 678.' });
    if (!Number.isFinite(amount) || amount < 1 || amount > 250000) return res.status(400).json({ error: 'Amount is not valid.' });

    const reference = String(req.body.reference || 'CampusStay').replace(/[^A-Za-z0-9]/g, '');
    const out = await stkPush({ phone, amount, reference, description: req.body.description });
    await db.collection('payments').doc(out.CheckoutRequestID).set({
      studentId: user.uid, phone, amount, reference, listingId: req.body.listingId ?? null,
      status: 'pending', createdAt: admin.firestore.FieldValue.serverTimestamp(),
    });
    res.json({ checkoutId: out.CheckoutRequestID, message: out.CustomerMessage });
  } catch (e) {
    console.error('stk', e);
    res.status(502).json({ error: e.message || 'M-Pesa is not responding. Try again.' });
  }
});

app.post('/mpesa/callback', async (req, res) => {
  // Daraja expects a quick 200 whatever happens.
  res.json({ ResultCode: 0, ResultDesc: 'Accepted' });
  if (process.env.CALLBACK_SECRET && req.query.secret !== process.env.CALLBACK_SECRET) return console.warn('callback with wrong secret');
  const r = parseCallback(req.body);
  if (!r) return;
  await db.collection('payments').doc(r.id).set({
    status: r.ok ? 'paid' : 'failed', resultCode: r.code, resultMessage: r.message,
    receipt: r.receipt, paidAmount: r.amount, updatedAt: admin.firestore.FieldValue.serverTimestamp(),
  }, { merge: true }).catch((e) => console.error('callback save', e));
});

const port = process.env.PORT || 8080;
if (require.main === module) app.listen(port, () => console.log(`Campus Stay M-Pesa server on :${port}`));
module.exports = app;
