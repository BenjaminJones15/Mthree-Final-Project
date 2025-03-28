import React, { useEffect, useState } from 'react';
import './Reservations.css';
import Header from '../Header.js';
import { useNavigate } from 'react-router-dom';
import DateTimePicker from '../DateTimePicker.js';
import Dropdown from '../Dropdown.js';

const Reservations = () => {
  const [client, setClient] = useState(null);
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const [reservations, setReservations] = useState([]); // For storing reservation data
  const clientId = localStorage.getItem('clientId'); // Must be set after login
  const [editReservationDateTime, setEditReservationDateTime] = useState(null);
  const [editTableId, setEditTableId] = useState('');
  const [editedReservation, setEditedReservation] = useState({
    reservationId: "",
    reservationDateTime: "",
    tableId: "",
    clientId: ""
  });
  const [showEditModal, setShowEditModal] = useState(false);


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

  const editReservation = (reservation) => {
    setEditedReservation({
      reservationId: reservation.reservationId,
      clientId: clientId,
      reservationDateTime: reservation.reservationDateTime,
      tableId: reservation.tableId,
    });

    setShowEditModal(true);
  };

  const handleSaveEdit = async () => {

    const stringdate = editReservationDateTime.toISOString();
    const reservationDateTime = stringdate.split('.')[0];
    setEditedReservation({
      ...editedReservation,
      reservationDateTime: reservationDateTime,
      tableId: editTableId // Include tableId in the update as well
    });

    try {
      const res = await fetch(`http://localhost:8080/api/reservation/${editedReservation.reservationId}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          ...editedReservation,
          reservationDateTime,  // Add updated reservationDateTime here
          tableId: editTableId  // Add updated tableId here
        }),
      });

      const result = await res.text();
      if (!res.ok) throw new Error(result);

      setShowEditModal(false);

      setTimeout(function () {
        window.location.reload();
      }, 500);
    } catch (err) {
      console.error(err);
      alert(err);
    }

  }

  const navigateReservation = () => {
    navigate('/reservation')
  };

  const deleteReservation = async (reservation) => {
    
    try {
      const res = await fetch(`http://localhost:8080/api/reservation/${reservation.reservationId}`, {
        method: "DELETE",
      });

      const result = await res.text();
      if (!res.ok) throw new Error(result);

      setTimeout(function () {
        window.location.reload();
      }, 500);
    } catch (err) {
      console.error(err);
      alert(err);
    }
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

              <button className="edit-reservation-button" onClick={() => editReservation(reservation)}> Edit reservation </button>
              <button className="delete-reservation-button" onClick={() => deleteReservation(reservation)}> Delete reservation </button>

            </div>
          ))
        ) : client ? (
          <div>
            <p>Loading reservations...</p>
          </div>
        ) : (
          <div></div>
        )}
      </div>

      {/* Modal */}
      {showEditModal && (
        <div className="modal-backdrop">
          <div className="modal">
            <h3>Edit Reservation</h3>

            <div className="DateTime">
              <DateTimePicker onDateChange={setEditReservationDateTime} />
            </div>

            <div className="TableId">
              <Dropdown options={[1, 2, 3, 4, 5]} onSelect={setEditTableId} />
            </div>

            <div className="modal-actions">
              <button onClick={handleSaveEdit}>Save</button>
              <button onClick={() => setShowEditModal(false)}>Cancel</button>
            </div>
          </div>
        </div>
      )}

      {client ? (
        <div>
          <button className="create-reservation-button" onClick={navigateReservation}>📅 Create Reservation</button>
        </div>
      ) : (
        <div></div>
      )}



    </div >

  );
};

export default Reservations;
