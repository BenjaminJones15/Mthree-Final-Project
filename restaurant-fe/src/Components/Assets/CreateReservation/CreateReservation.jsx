import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './CreateReservation.css';
import Header from '../Header.js';
import DateTimePicker from '../DateTimePicker.js';
import Dropdown from '../Dropdown.js';

const CreateReservation = () => {
  const [client, setClient] = useState(null);
  const navigate = useNavigate();
  const [error, setError] = useState('');
  const [inputReservationDateTime, setInputReservationDateTime] = useState(null);
  const [tableId, setTableId] = useState('');
  const [message, setMessage] = useState('');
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

  const createRes = async () => {
    if (!client) return;

    if (inputReservationDateTime != null) {
      const stringdate = inputReservationDateTime.toISOString();
      const reservationDateTime = stringdate.split('.')[0];

      try {

        const res = await fetch('http://localhost:8080/api/reservation',
          {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', },
            body: JSON.stringify({ reservationDateTime, tableId, clientId }),
          }
        )

        const result = await res.text();
        setMessage(result);
        navigate('/reservation/last')

      } catch (err) {
        console.error(err);
        setMessage("An error occurred");
      }
    }

  }

  return (

    <div className='page'>

      <Header />

      <div className='container'>

        <div className="title">
          <h2>📅 Reservation Information</h2>
          <div className='underline'></div>
        </div>

        {error && <div className="error-message">{error}</div>}

        {client ? (
          <div>
            <p>Loading reservations...</p>
            <h3>Select Table:</h3>

            <div className="TableId">
              <Dropdown options={[1, 2, 3, 4, 5]} onSelect={setTableId} />
            </div>

            <h3>Select Reservation Date and Time:</h3>

            <div className="DateTime">
              <DateTimePicker onDateChange={setInputReservationDateTime} />
            </div>

            {/* Create Button */}
            <button className="create-button" onClick={createRes}>Create Reservation</button>

            {/* Message Display */}
            {message && <div className="message">{message}</div>}
          </div>
        ) : (
          <div></div>
        )}


      </div>
    </div>


  );
};

export default CreateReservation;
