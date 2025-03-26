import './App.css';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Login from './Components/Assets/Login-Signup/Login';
import Signup from './Components/Assets/Login-Signup/Sign-up';
import Profile from './Components/Assets/Profile/Profile';
import ReservationConfirmation from './Components/Assets/ReservationConfirmation/ReservationConfirmation';
import Reservations from './Components/Assets/AllReservations/Reservations';
import CreateReservation from './Components/Assets/CreateReservation/CreateReservation';


import Menu from './Components/Assets/Menu/Menu';
import Orders from './Components/Assets/Order/Order';
function App() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<Login />} />
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/profile" element={<Profile />} />
        <Route path="/reservation/last" element={<ReservationConfirmation />}/>
        <Route path="/reservations" element={<Reservations />}/>
        <Route path="/reservation" element={<CreateReservation />}/>
        <Route path="/menu" element={<Menu />} />
        <Route path="/orders" element={<Orders />} />
      </Routes>
    </Router>
  );
}

export default App;
