import React, { useEffect, useState } from "react";
import "./Menu.css";
import { useNavigate } from 'react-router-dom';
import Header from '../Header.js';
import { data } from "react-router-dom";

const Menu = () => {
  const [items, setItems] = useState([]);
  const [activeOrderId, setActiveOrderId] = useState(null);
  const [client, setClient] = useState(null);
  const navigate = useNavigate();
  const [error, setError] = useState('');
  const clientId = localStorage.getItem("clientId");
  const [showAddModal, setShowAddModal] = useState(false);
  const [newItem, setNewItem] = useState({
    itemName: "",
    itemPrice: "",
    Gluten: false,
    Seafood: false,
    Eggs: false,
    Nuts: false,
    Dairy: false,
  });

  useEffect(() => {
    const fetchClient = async () => {
      try {
        const res = await fetch(`http://localhost:8080/api/client/${clientId}`);
        if (!res.ok) throw new Error(await res.text());

        const data = await res.json();
        setClient(data);
      } catch (err) {
        console.error(err);
        setError("❌ No user logged in.");
      }
    };

    if (clientId) {
      fetchClient();
    } else {
      setError("⚠️ You are not logged in.");
    }
  }, [clientId]);

  useEffect(() => {
    const clientId = localStorage.getItem("clientId");

    // Fetch menu items
    fetch("http://localhost:8080/api/menu")
      .then((res) => res.json())
      .then((data) => {
        console.log("Fetched Menu Items:", data);
        setItems(data);
      })
      .catch((err) => {
        console.error("Error fetching menu:", err);
      });

    // Fetch or create active order for this client
    fetch(`http://localhost:8080/api/client/active/${clientId}`)
      .then((res) => res.json())
      .then((data) => {
        console.log("Active order:", data);
        setActiveOrderId(data.orderId);
      })
      .catch((err) => {
        console.error("Error fetching active order:", err);
      });
  }, []);

  const handleAddToCart = (item) => {
    if (!activeOrderId) {
      alert("No active order found. Please try again.");
      return;
    }

    fetch(`http://localhost:8080/api/${activeOrderId}/additem/${item.itemId}`, {
      method: "POST",
    })
      .then((res) => {
        if (!res.ok) throw new Error("Failed to add item to order");
        return res.json();
      })
      .then((data) => {
        console.log("Item added to order:", data);
        alert(`Added "${item.itemName}" to your order.`);
      })
      .catch((err) => {
        console.error("Error adding item to cart:", err);
        alert("Something went wrong while adding the item.");
      });
  };

  const deleteItem = (itemId) => {
    fetch(`http://localhost:8080/api/item/${itemId}`, {
      method: "DELETE",
    });

    setTimeout(function () {
      window.location.reload();
    }, 500);
  };

  const handleAddItem = () => {
    fetch("http://localhost:8080/api/item", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(newItem),
    })
      .then((res) => {
        if (!res.ok) throw new Error("Failed to add item");
        return res.text();
      })
      .then(() => {
        setShowAddModal(false);
        setNewItem({
          itemName: "",
          itemPrice: "",
          Gluten: false,
          Seafood: false,
          Eggs: false,
          Nuts: false,
          Dairy: false,
        });
        // Refetch menu items
        fetch("http://localhost:8080/api/menu")
          .then((res) => res.json())
          .then(setItems);
      })
      .catch((err) => {
        console.error(err);
        alert("Error adding item");
      });
  };

  return (
    <div className="page">
      <Header />

      {error && <div className="error-message">{error}</div>}

      {client ? (

        client.admin ? (
          <>

            <button className="add-item-button" onClick={() => setShowAddModal(true)}> + </button>

            {/* Modal */}
            {showAddModal && (
              <div className="modal-backdrop">
                <div className="modal">
                  <h3>Add New Menu Item</h3>

                  <input
                    type="text"
                    placeholder="Item Name"
                    value={newItem.itemName}
                    onChange={(e) =>
                      setNewItem({ ...newItem, itemName: e.target.value })
                    }
                  />
                  <input
                    type="number"
                    placeholder="Item Price"
                    value={newItem.itemPrice}
                    onChange={(e) =>
                      setNewItem({ ...newItem, itemPrice: e.target.value })
                    }
                  />

                  <div className="checkboxes">
                    {["Gluten", "Seafood", "Eggs", "Nuts", "Dairy"].map(
                      (allergen) => (
                        <label key={allergen}>
                          <input
                            type="checkbox"
                            checked={newItem[allergen]}
                            onChange={(e) =>
                              setNewItem({ ...newItem, [allergen]: e.target.checked })
                            }
                          />
                          {allergen}
                        </label>
                      )
                    )}
                  </div>

                  <div className="modal-actions">
                    <button onClick={handleAddItem}>Add</button>
                    <button onClick={() => setShowAddModal(false)}>Cancel</button>
                  </div>
                </div>
              </div>
            )}

            <div className="menu-grid">
              {items.map((item) => (
                <div className="menu-card" key={item.itemId}>
                  <img className="item-photo" src={`/Images/${item.itemName}.jpg`} width="250" height="250" />
                  <button className="delete-button" onClick={() => deleteItem(item.itemId)}> Delete Item</button>
                  <h3>{item.itemName}</h3>
                  {item.currentAllergen.length > 0 ? (
                    item.currentAllergen.map((a) => (
                      <h4 className="allergen-name" key={a.allergenId}>{a.allergenName}, </h4>
                    ))
                  ) : (
                    <h4>No Allergens</h4>
                  )}
                  <p className="menu-price">£ {item.itemPrice}</p>
                  <button
                    className="cart-button"
                    onClick={() => handleAddToCart(item)}
                  >
                    {" "}
                    Add to Cart
                  </button>
                </div>
              ))}
            </div>
          </>
        ) : (
          <div className="menu-grid">
            {items.map((item) => (
              <div className="menu-card" key={item.itemId}>
                <img
                  className="item-photo"
                  src={`/Images/${item.itemName}.jpg`}
                  width="250"
                  height="250"
                />
                <h3>{item.itemName}</h3>
                  {item.currentAllergen.length > 0 ? (
                    item.currentAllergen.map((a) => (
                      <h4 className="allergen-name" key={a.allergenId}>{a.allergenName}, </h4>
                    ))
                  ) : (
                    <h4>No Allergens</h4>
                  )}
                <p className="menu-price">£ {item.itemPrice}</p>
                <button
                  className="cart-button"
                  onClick={() => handleAddToCart(item)}
                >
                  {" "}
                  Add to Cart
                </button>
              </div>
            ))}
          </div>
        )
      ) : (
        <div></div>
      )}

      {/* add items to menu */}
      {client?.admin && (
        <button
          className="add-item-button"
          onClick={() => setShowAddModal(true)}
        >
          +
        </button>
      )}

      {/* Modal */}
      {showAddModal && (
        <div className="modal-backdrop">
          <div className="modal">
            <h3>Add New Menu Item</h3>

            <input
              type="text"
              placeholder="Item Name"
              value={newItem.itemName}
              onChange={(e) =>
                setNewItem({ ...newItem, itemName: e.target.value })
              }
            />
            <input
              type="number"
              placeholder="Item Price"
              value={newItem.itemPrice}
              onChange={(e) =>
                setNewItem({ ...newItem, itemPrice: e.target.value })
              }
            />

            <div className="checkboxes">
              {["Gluten", "Seafood", "Eggs", "Nuts", "Dairy"].map(
                (allergen) => (
                  <label key={allergen}>
                    <input
                      type="checkbox"
                      checked={newItem[allergen]}
                      onChange={(e) =>
                        setNewItem({ ...newItem, [allergen]: e.target.checked })
                      }
                    />
                    {allergen}
                  </label>
                )
              )}
            </div>

            <div className="modal-actions">
              <button onClick={handleAddItem}>Add</button>
              <button onClick={() => setShowAddModal(false)}>Cancel</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default Menu;
