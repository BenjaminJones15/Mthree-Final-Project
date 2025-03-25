import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './Header.css';

const Header = () => {

  const navigate = useNavigate();


  const navigateProfile = () => {
    navigate('/profile')
  };

  const navigateReservations = () => {
    navigate('/reservations')
  };

  const navigateMenu = () => {
    navigate('/menu')
  };

  const navigateCheckout = () => {
    navigate('/checkout')
  };

  const handleLogout = () => {
    localStorage.clear();
    window.location.href = '/login';
  };

  return (
    <div className="header" id="floatingHeader">
      <button className="reservation-button" onClick={navigateReservations}>📅 Reservations</button>
      <button className="menu-button" onClick={navigateMenu}>🍜 Menu</button>
      <button className="checkout-button" onClick={navigateCheckout}>🛒 Checkout</button>

      <button className="profile-button" onClick={navigateProfile}>👤 Profile</button>
      <button className="log-out-button" onClick={handleLogout}>🔓 Logout</button>
    </div>
  );
}

export default Header;
