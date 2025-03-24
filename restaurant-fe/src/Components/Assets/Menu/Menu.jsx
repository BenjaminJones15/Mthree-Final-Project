import React, { useEffect, useState } from "react";
import "./Menu.css";
import { data } from "react-router-dom";

const Menu = () => {
  const [items, setItems] = useState([]);

  useEffect(() => {
    fetch("http://localhost:8080/api/menu")
      .then((res) => res.json())
      .then((data) => {
        console.log("Fetched Menu Items:", data);
        setItems(data);
      })
      .catch((err) => {
        console.error("Error fetching menu:", err);
      });
  }, []);

  return (
    <div className="menu-grid">
      {items.map((item) => (
        <div className="menu-card" key={item.itemId}>
          <h3>{item.itemName}</h3>

          <p className="menu-price">${item.itemPrice}</p>
          <button className="menu-button">Add to Cart</button>
        </div>
      ))}
    </div>
  );
};

export default Menu;
