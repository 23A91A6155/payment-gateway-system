/*import { createOrder, payOrder } from "../api";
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
}*/
import { createOrder, payOrder } from "../api";
import { useState } from "react";

export default function Checkout() {
  const [loading, setLoading] = useState(false);

  async function handlePay() {
    try {
      setLoading(true);

      // 1️⃣ Create order
      const order = await createOrder(499);

      // 2️⃣ Pay order
      const payment = await payOrder(order.id);

      // 3️⃣ SUCCESS → notify parent (SDK)
      if (payment.status === "SUCCESS") {
        window.parent.postMessage(
          {
            type: "payment_success",
            data: {
              paymentId: payment.id,
              orderId: order.id,
              amount: 499
            }
          },
          "*"
        );
      }
      // 4️⃣ FAILURE → notify parent
      else {
        window.parent.postMessage(
          {
            type: "payment_failed",
            data: {
              reason: "Payment failed"
            }
          },
          "*"
        );
      }
    } catch (error) {
      // 5️⃣ ERROR → notify parent
      window.parent.postMessage(
        {
          type: "payment_failed",
          data: {
            reason: error.message || "Something went wrong"
          }
        },
        "*"
      );
    } finally {
      setLoading(false);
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

