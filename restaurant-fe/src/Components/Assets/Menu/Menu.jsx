import React, { useEffect, useState } from "react";
import "./Menu.css";

const Menu = () => {
  const [items, setItems] = useState([]);

  useEffect(() => {
    // Replace this with a real fetch from your backend later
    fetch("http://localhost:8080/api/menu") // optional backend
      .then((res) => res.json())
      .then((data) => setItems(data))
      .catch(() => {
        // fallback if API fails
        setItems([
          {
            id: 1,
            name: "Margherita Pizza",
            price: 8.99,
            description: "Classic with mozzarella & basil",
          },
          {
            id: 2,
            name: "Spaghetti Carbonara",
            price: 11.5,
            description: "Creamy sauce with pancetta",
          },
          {
            id: 3,
            name: "Tiramisu",
            price: 5.5,
            description: "Coffee-flavored dessert",
          },
        ]);
      });
  }, []);

  return (
    <div className="menu-grid">
      {items.map((item) => (
        <div className="menu-card" key={item.id}>
          <h3>{item.name}</h3>
          <p className="menu-description">{item.description}</p>
          <p className="menu-price">${item.price.toFixed(2)}</p>
          <button className="menu-button">Add to Cart</button>
        </div>
      ))}
    </div>
  );
};

export default Menu;
