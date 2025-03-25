import React, { useEffect, useState } from 'react';
import './Profile.css';
import Header from '../Header.js';

const Profile = () => {
  const [client, setClient] = useState(null);
  const [error, setError] = useState('');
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
        setError('❌ Failed to load profile.');
      }
    };

    if (clientId) {
      fetchClient();
    } else {
      setError('⚠️ You are not logged in.');
    }
  }, [clientId]);

  const handleLogout = () => {
    localStorage.clear();
    window.location.href = '/login';
  };

  return (

    <div className="page">

      <Header />

      <div className="profile-container">
        <h2>👤 User Profile</h2>

        {error && <div className="error-message">{error}</div>}

        {client ? (
          <div className="profile-card">
            <p><strong>Name:</strong> {client.clientName}</p>
            <p><strong>Email:</strong> {client.email}</p>

            <button className="logout-button" onClick={handleLogout}>
              🔓 Logout
            </button>
          </div>
        ) : !error ? (
          <p>Loading profile...</p>
        ) : null}
      </div>

    </div>


  );
};

export default Profile;
