const test = require('node:test');
const assert = require('node:assert');
const { timestamp, password, normalizePhone, parseCallback, chargeAmount } = require('../daraja');

test('timestamp is 14 digits in Kenyan time', () => {
  assert.strictEqual(timestamp(new Date('2026-12-20T09:05:07Z')), '20261220120507');
});

test('password is base64 of shortcode + passkey + timestamp', () => {
  assert.strictEqual(Buffer.from(password('174379', 'key', '20261220120507'), 'base64').toString(), '174379key20261220120507');
});

test('phone numbers are normalised to 2547XXXXXXXX', () => {
  assert.strictEqual(normalizePhone('0712 345 678'), '254712345678');
  assert.strictEqual(normalizePhone('712345678'), '254712345678');
  assert.strictEqual(normalizePhone('+254 110 345 678'), '254110345678');
  assert.strictEqual(normalizePhone('0512345678'), null);
  assert.strictEqual(normalizePhone('12345'), null);
});

test('successful callback is parsed', () => {
  const r = parseCallback({ Body: { stkCallback: { CheckoutRequestID: 'ws_CO_1', ResultCode: 0, ResultDesc: 'ok',
    CallbackMetadata: { Item: [{ Name: 'Amount', Value: 500 }, { Name: 'MpesaReceiptNumber', Value: 'SLK4H7XQ2P' }, { Name: 'PhoneNumber', Value: 254712345678 }] } } } });
  assert.deepStrictEqual(r, { id: 'ws_CO_1', ok: true, code: 0, message: 'ok', receipt: 'SLK4H7XQ2P', amount: 500, phone: '254712345678' });
});

test('cancelled payment is parsed as not ok', () => {
  const r = parseCallback({ Body: { stkCallback: { CheckoutRequestID: 'ws_CO_2', ResultCode: 1032, ResultDesc: 'Request cancelled by user' } } });
  assert.strictEqual(r.ok, false);
  assert.strictEqual(r.code, 1032);
});

test('sandbox test payments are always KES 1; production sends the real amount', () => {
  assert.strictEqual(chargeAmount(7600, 'sandbox'), 1);
  assert.strictEqual(chargeAmount(7600, undefined), 1);
  assert.strictEqual(chargeAmount(7600.4, 'production'), 7600);
});
