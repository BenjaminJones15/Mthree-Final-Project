import React, { useEffect, useState } from "react";
import "./Order.css"; // Optional: custom styles
import Header from '../Header.js';

const Orders = () => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [expandedOrderId, setExpandedOrderId] = useState(null);
  const [error, setError] = useState('');
  const [showCheckout, setShowCheckout] = useState(false);
  const [checkoutOrderId, setCheckoutOrderId] = useState(null);
  const [paymentMethod, setPaymentMethod] = useState("Card");
  const [paypalTransactionId, setPaypalTransactionId] = useState("");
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

  const handleConfirmCheckout = () => {
    fetch(`http://localhost:8080/api/${checkoutOrderId}/checkout`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        paymentMethod,
        paypalTransactionId:
          paymentMethod === "PayPal" ? paypalTransactionId : null,
      }),
    })
      .then((res) => res.text())
      .then((message) => {
        alert(message);
        setShowCheckout(false);
        setCheckoutOrderId(null);

        // Refresh orders after checkout
        const clientId = localStorage.getItem("clientId");
        fetch(`http://localhost:8080/api/orders/${clientId}`)
          .then((res) => res.json())
          .then((data) => setOrders(data));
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
                        {item.itemName} – ${item.itemPrice}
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

                {paymentMethod === "PayPal" && (
                  <>
                    <label>PayPal Transaction ID:</label>
                    <input
                      type="text"
                      value={paypalTransactionId}
                      onChange={(e) => setPaypalTransactionId(e.target.value)}
                      placeholder="e.g. PAYPAL-123456"
                    />
                  </>
                )}
                <label>Email Address:</label>
                <input
                  type="email"
                  value={payerEmail}
                  onChange={(e) => setPayerEmail(e.target.value)}
                  placeholder="you@example.com"
                  required
                />

                <div className="modal-actions">
                  <button onClick={handleConfirmCheckout}>Confirm</button>
                  <button onClick={() => setShowCheckout(false)}>Cancel</button>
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
