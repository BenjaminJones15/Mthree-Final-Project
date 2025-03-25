import React, { useEffect, useState } from "react";
import "./Menu.css";
import Header from '../Header.js';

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

    <div className='page'>

      <Header />

      <div className="menu-grid">
        {items.map((item) => (
          <div className="menu-card" key={item.itemId}>
            <img className="item-photo" src={`/Images/${item.itemName}.jpg`} width="250" height="250" />
            <h3>{item.itemName}</h3>
            <p className="menu-price">£ {item.itemPrice}</p>
            <button className="cart-button">Add to Cart</button>
          </div>
        ))}
      </div>

    </div>


  );
};

export default Menu;
