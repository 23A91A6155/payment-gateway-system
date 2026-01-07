import { createOrder, payOrder } from "../api";
import { useState } from "react";
import { useNavigate } from "react-router-dom";

export default function Checkout() {
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  async function handlePay() {
    setLoading(true);

    const order = await createOrder(499);

    const payment = await payOrder(order.id);

    if (payment.status === "SUCCESS") {
      navigate("/success");
    } else {
      navigate("/failure");
    }
  }

  return (
    <div style={{ padding: 40 }}>
      <h2>Checkout</h2>
      <p>Amount: ₹499</p>
      <button onClick={handlePay} disabled={loading}>
        {loading ? "Processing..." : "Pay Now"}
      </button>
    </div>
  );
}
