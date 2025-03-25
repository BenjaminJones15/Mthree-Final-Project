import React, { useEffect, useState } from 'react';
import './ReservationConfirmation.css';
import Header from '../Header.js';

const ReservationConfirmation = () => {
  const [client, setClient] = useState(null);
  const [error, setError] = useState('');
  const [reservation, setReservation] = useState(null); // For storing reservation data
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
    const fetchReservation = async () => {
      if (!client) return;

      try {
        const res = await fetch('http://localhost:8080/api/reservation/last',
          {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', },
            body: JSON.stringify({ clientId: clientId }),
          }
        )
        if (!res.ok) throw new Error(await res.text());

        const data = await res.json();
        setReservation(data);

      } catch (err) {
        console.error(err);
        setError('❌ Cannot find last reservation for given user');
      }

    };

    if (clientId) {
      fetchReservation();
    } else {
      setError('⚠️ You are not logged in.');
    }

  }, [client]);


  return (

    <div className="page">

      <Header />

      <div className="reservation-container">
        <h2>📅 Reservation Information</h2>

        {error && <div className="error-message">{error}</div>}

        {reservation ? (
          <div className="reservation-card">
            <p><strong>📅 Reservation Date:</strong> {reservation.reservationDateTime.split('T')[0]}</p>
            <p><strong>⏰ Reservation Time:</strong> {reservation.reservationDateTime.split('T')[1]}</p>
            <p><strong>🍴 Table Id:</strong> {reservation.reservationTable.tableId}</p>
          </div>
        ) : !error ? (
          <p>Loading reservation...</p>
        ) : null}
      </div>

    </div>


  );
};

export default ReservationConfirmation;
