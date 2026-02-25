// src/api.js

const API_BASE = "http://localhost:8000/api/v1";

const HEADERS = {
  "Content-Type": "application/json",
  "X-Api-Key": "key_test_abc123",
  "X-Api-Secret": "secret_test_xyz789",
};

export async function createOrder(amount) {
  const res = await fetch(`${API_BASE}/orders`, {
    method: "POST",
    headers: HEADERS,
    body: JSON.stringify({
      amount: amount * 100, // backend expects paise
      currency: "INR",
      receipt: "rcpt_" + Date.now(),
      notes: { source: "ui" },
    }),
  });

  if (!res.ok) {
    const t = await res.text();
    throw new Error("Order failed: " + t);
  }

  return res.json();
}

export async function payOrder(orderId, data) {
  const res = await fetch(`${API_BASE}/payments`, {
    method: "POST",
    headers: HEADERS,
    body: JSON.stringify({
      order_id: orderId,
      ...data,
    }),
  });

  if (!res.ok) {
    const t = await res.text();
    throw new Error("Payment failed: " + t);
  }

  return res.json();
}