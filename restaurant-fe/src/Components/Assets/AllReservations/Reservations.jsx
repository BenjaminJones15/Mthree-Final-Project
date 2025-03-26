import React, { useEffect, useState } from 'react';
import './Reservations.css';
import Header from '../Header.js';
import { useNavigate } from 'react-router-dom';

const Reservations = () => {
  const [client, setClient] = useState(null);
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const [reservations, setReservations] = useState([]); // For storing reservation data
  const clientId = localStorage.getItem('clientId'); // Must be set after login

  console.log(client);
  useEffect(() => {
    const fetchClient = async () => {
      try {
        const res = await fetch(`http://localhost:8080/api/client/${clientId}`);
        if (!res.ok) throw new Error(await res.text());

        const data = await res.json();
        setClient(data);
      } catch (err) {
        console.error(err);
        setError('❌ No user logged in.');
      }
    };

    if (clientId) {
      fetchClient();
    } else {
      setError('⚠️ You are not logged in.');
    }
  }, [clientId]);

  useEffect(() => {
    const fetchReservations = async () => {
      if (!client) return;

      try {
        const res = await fetch('http://localhost:8080/api/reservations',
          {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', },
            body: JSON.stringify({ clientId: clientId }),
          }
        )
        if (!res.ok) throw new Error(await res.text());

        const data = await res.json();
        setReservations(data);

      } catch (err) {
        console.error(err);
        setError('❌ Cannot find last reservation for given user');
      }

    };

    if (clientId) {
      fetchReservations();
    } else {
      setError('⚠️ You are not logged in.');
    }

  }, [client]);

  const navigateReservation = () => {
    navigate('/reservation')
  };

  return (
    <div className="page">

      <Header />

      <div className="reservation-container">
        <h2>📅 All Reservations</h2>

        {error && <div className="error-message">{error}</div>}

        {reservations.length > 0 ? (
          reservations.map((reservation) => (
            <div className="reservation-card">
              <p><strong>📅 Reservation Date:</strong> {reservation.reservationDateTime.split('T')[0]}</p>
              <p><strong>⏰ Reservation Time:</strong> {reservation.reservationDateTime.split('T')[1]}</p>
              <p><strong>🍴 Table Id:</strong> {reservation.reservationTable.tableId}</p>
            </div>
          ))
        ) : client ? (
          <div>
            <p>Loading reservations...</p>
            <button className="create-reservation-button" onClick={navigateReservation}>📅 Create Reservation</button>
          </div>
        ) : (
          <div></div>
        )}
      </div>



    </div >

  );
};

export default Reservations;
