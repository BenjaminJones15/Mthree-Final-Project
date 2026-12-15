import React, { useEffect, useState } from "react";
import "./Order.css"; // Optional: custom styles
import Header from '../Header.js';
import { PayPalScriptProvider, PayPalButtons } from "@paypal/react-paypal-js";

const API = "http://localhost:8080/api";
const PAYPAL_OPTIONS = {
  clientId: process.env.REACT_APP_PAYPAL_CLIENT_ID || "test",
  currency: process.env.REACT_APP_PAYPAL_CURRENCY || "GBP",
  intent: "capture",
};

const Orders = () => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [expandedOrderId, setExpandedOrderId] = useState(null);
  const [showCheckout, setShowCheckout] = useState(false);
  const [checkoutOrderId, setCheckoutOrderId] = useState(null);
  const [paymentMethod, setPaymentMethod] = useState("Card");
  const [payerEmail, setPayerEmail] = useState(
    localStorage.getItem("email") || ""
  );
  const [loggedIn, setLoggedIn] = useState(false);;

  useEffect(() => {
    const clientId = localStorage.getItem("clientId");
    if (!clientId) setLoggedIn(false);
    if (!clientId) return;

    if (clientId) setLoggedIn(true);

    fetch(`http://localhost:8080/api/orders/${clientId}`)
      .then((res) => {
        if (!res.ok) throw new Error("Failed to fetch orders");
        return res.json();
      })
      .then((data) => {
        setOrders(data);
        setLoading(false);
      })
      .catch((err) => {
        console.error("Error fetching orders:", err);
        setLoading(false);
      });
  }, []);

  const toggleExpand = (orderId) => {
    setExpandedOrderId((prev) => (prev === orderId ? null : orderId));
  };

  const handleOpenCheckout = (orderId) => {
    setCheckoutOrderId(orderId);
    setShowCheckout(true);
  };

  const refreshOrders = () => {
    const clientId = localStorage.getItem("clientId");
    return fetch(`${API}/orders/${clientId}`)
      .then((res) => res.json())
      .then((data) => setOrders(data));
  };

  const closeCheckout = () => {
    setShowCheckout(false);
    setCheckoutOrderId(null);
    setPaymentMethod("Card");
  };

  // PayPal step 1: ask our backend to create the PayPal order (it works out the
  // total from the order's items) and hand the PayPal order id to the button.
  const createPayPalOrder = async () => {
    const res = await fetch(`${API}/${checkoutOrderId}/paypal/create`, {
      method: "POST",
    });
    if (!res.ok) throw new Error(await res.text());
    const data = await res.json();
    return data.id;
  };

  // PayPal step 2: the buyer approved the payment, so our backend captures it
  // and records the payment against the order.
  const capturePayPalOrder = async (data) => {
    const res = await fetch(`${API}/${checkoutOrderId}/paypal/capture`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ paypalOrderId: data.orderID }),
    });
    const message = await res.text();
    alert(res.ok ? message : `PayPal payment failed: ${message}`);
    if (res.ok) {
      closeCheckout();
      await refreshOrders();
    }
  };

  const handlePayPalError = (err) => {
    console.error("PayPal error:", err);
    alert("PayPal payment failed. Please try again.");
  };

  const handleConfirmCheckout = () => {
    fetch(`${API}/${checkoutOrderId}/checkout`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        paymentMethod,
        paypalTransactionId: null,
      }),
    })
      .then((res) => res.text())
      .then((message) => {
        alert(message);
        closeCheckout();
        return refreshOrders();
      })
      .catch((err) => {
        console.error("Checkout error:", err);
        alert("Checkout failed.");
      });
  };

  return (

    <div className='page'>

      <Header />

      {!loggedIn ? (
        <p className="message">❌ No user logged in</p>
      ) : loading ? (
        <p className="message">Loading orders...</p>
      ) : orders.length === 0 ? (
        <p className="message">No orders found.</p>
      ) : (
        <div className="orders-container">
          <h2>Your Orders</h2>
          {orders.map((order) => (
            <div key={order.orderId} className="order-card">
              <div
                className="order-summary"
                onClick={() => toggleExpand(order.orderId)}
              >
                <h3>Order #{String(order.orderId).padStart(4, "0")}</h3>
                <p>
                  <strong>Date:</strong>{" "}
                  {new Date(order.orderDateTime).toLocaleString()}
                </p>
                <button className="expand-button">
                  {expandedOrderId === order.orderId
                    ? "Hide Details"
                    : "View Details"}
                </button>
              </div>

              {expandedOrderId === order.orderId && (
                <div className="order-details">
                  <h4>Items:</h4>
                  <ul>
                    {order.currentItems.map((item) => (
                      <li key={item.itemId}>
                        {item.itemName} – £{item.itemPrice}
                      </li>
                    ))}
                  </ul>

                  {order.paymentDetails ? (
                    <p className="paid-label">✅ Order Processed</p>
                  ) : (
                    <button
                      className="checkout-btn"
                      onClick={() => handleOpenCheckout(order.orderId)}
                    >
                      Checkout
                    </button>
                  )}
                </div>
              )}
            </div>
          ))}

          {/* Checkout Modal */}
          {showCheckout && (
            <div className="modal-backdrop">
              <div className="checkout-modal">
                <h3>Checkout Order #{checkoutOrderId}</h3>

                <label>Payment Method:</label>
                <select
                  value={paymentMethod}
                  onChange={(e) => setPaymentMethod(e.target.value)}
                >
                  <option value="Card">Card</option>
                  <option value="Cash">Cash</option>
                  <option value="PayPal">PayPal</option>
                </select>

                <label>Email Address:</label>
                <input
                  type="email"
                  value={payerEmail}
                  onChange={(e) => setPayerEmail(e.target.value)}
                  placeholder="you@example.com"
                  required
                />

                {paymentMethod === "PayPal" && (
                  <div className="paypal-buttons">
                    <PayPalScriptProvider options={PAYPAL_OPTIONS}>
                      <PayPalButtons
                        style={{ layout: "vertical" }}
                        createOrder={createPayPalOrder}
                        onApprove={capturePayPalOrder}
                        onError={handlePayPalError}
                      />
                    </PayPalScriptProvider>
                  </div>
                )}

                <div className="modal-actions">
                  {paymentMethod !== "PayPal" && (
                    <button onClick={handleConfirmCheckout}>Confirm</button>
                  )}
                  <button onClick={closeCheckout}>Cancel</button>
                </div>
              </div>
            </div>
          )}
        </div>
      )}



    </div>

  );
};

export default Orders;
