import React, { useEffect, useState } from "react";

const Orders = ({ clientId }) => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const clientId = localStorage.getItem("clientId");
    if (!clientId) return;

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
  }, [clientId]);

  if (loading) return <p>Loading orders...</p>;
  if (orders.length === 0) return <p>No orders found.</p>;

  return (
    <div className="orders-container">
      <h2>Your Orders</h2>
      {orders.map((order) => (
        <div key={order.orderId} className="order-card">
          <h3>Order #{order.orderId}</h3>
          <p>
            <strong>Date:</strong>{" "}
            {new Date(order.orderDateTime).toLocaleString()}
          </p>
          <h4>Items:</h4>
          <ul>
            {order.currentItems.map((item) => (
              <li key={item.itemId}>
                {item.itemName} – ${item.itemPrice}
              </li>
            ))}
          </ul>
        </div>
      ))}
    </div>
  );
};

export default Orders;
