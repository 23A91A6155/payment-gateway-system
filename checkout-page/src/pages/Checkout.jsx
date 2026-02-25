import { createOrder, payOrder } from "../api";
import { useState } from "react";

export default function Checkout() {
  const [method, setMethod] = useState(null);
  const [loading, setLoading] = useState(false);
  const [status, setStatus] = useState("idle"); // idle | processing | success | error
  const [errorMessage, setErrorMessage] = useState("");

  const [vpa, setVpa] = useState("");
  const [cardNumber, setCardNumber] = useState("");
  const [expiry, setExpiry] = useState("");
  const [cvv, setCvv] = useState("");
  const [cardName, setCardName] = useState("");

  async function handleUpiPay(e) {
    e.preventDefault();
    setLoading(true);
    setStatus("processing");

    try {
      const order = await createOrder(499);

      const payment = await payOrder(order.id, {
        method: "upi",
        amount: 499,
        vpa: vpa,
      });

      setStatus("success");
      console.log("UPI payment:", payment);
    } catch (err) {
      console.error(err);
      setStatus("error");
      setErrorMessage(err.message || "UPI payment failed");
    } finally {
      setLoading(false);
    }
  }

  async function handleCardPay(e) {
    e.preventDefault();
    setLoading(true);
    setStatus("processing");

    try {
      const order = await createOrder(499);

      const payment = await payOrder(order.id, {
        method: "card",
        amount: 499,
        card_number: cardNumber,
        expiry: expiry,
        cvv: cvv,
        cardholder_name: cardName,
      });

      setStatus("success");
      console.log("Card payment:", payment);
    } catch (err) {
      console.error(err);
      setStatus("error");
      setErrorMessage(err.message || "Card payment failed");
    } finally {
      setLoading(false);
    }
  }

  function reset() {
    setStatus("idle");
    setMethod(null);
    setErrorMessage("");
  }

  return (
    <div style={{ padding: 40 }}>
      <h2>Checkout</h2>

      {status === "idle" && !method && (
        <div>
          <button onClick={() => setMethod("upi")}>Pay with UPI</button>
          <button onClick={() => setMethod("card")}>Pay with Card</button>
        </div>
      )}

      {method === "upi" && status === "idle" && (
        <form onSubmit={handleUpiPay}>
          <input
            type="text"
            placeholder="example@upi"
            value={vpa}
            onChange={(e) => setVpa(e.target.value)}
            required
          />
          <button type="submit" disabled={loading}>
            {loading ? "Processing..." : "Pay ₹499"}
          </button>
        </form>
      )}

      {method === "card" && status === "idle" && (
        <form onSubmit={handleCardPay}>
          <input
            type="text"
            placeholder="Card Number"
            value={cardNumber}
            onChange={(e) => setCardNumber(e.target.value)}
            required
          />
          <input
            type="text"
            placeholder="MM/YY"
            value={expiry}
            onChange={(e) => setExpiry(e.target.value)}
            required
          />
          <input
            type="password"
            placeholder="CVV"
            value={cvv}
            onChange={(e) => setCvv(e.target.value)}
            required
          />
          <input
            type="text"
            placeholder="Cardholder Name"
            value={cardName}
            onChange={(e) => setCardName(e.target.value)}
            required
          />
          <button type="submit" disabled={loading}>
            {loading ? "Processing..." : "Pay ₹499"}
          </button>
        </form>
      )}

      {status === "processing" && <p>Processing...</p>}

      {status === "success" && (
        <div>
          <h3>✅ Payment Successful</h3>
          <button onClick={reset}>Make Another Payment</button>
        </div>
      )}

      {status === "error" && (
        <div>
          <p style={{ color: "red" }}>{errorMessage}</p>
          <button onClick={reset}>Retry</button>
        </div>
      )}
    </div>
  );
}