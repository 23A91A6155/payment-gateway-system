const API_BASE = "http://localhost:8000";

export async function createOrder(amount) {
  const res = await fetch(`${API_BASE}/orders`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      "X-API-KEY": "demo_key_123"
    },
    body: JSON.stringify({ amount })
  });
  return res.json();
}

export async function payOrder(orderId) {
  const res = await fetch(`${API_BASE}/payments`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      orderId,
      method: "CARD"
    })
  });
  return res.json();
}
