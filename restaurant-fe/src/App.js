import './App.css';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Login from './Components/Assets/Login-Signup/Login';
import Signup from './Components/Assets/Login-Signup/Sign-up';
import Profile from './Components/Assets/Profile/Profile';
import ReservationConfirmation from './Components/Assets/ReservationConfirmation/ReservationConfirmation';
function App() {
  return (
    <Router>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/profile" element={<Profile />} />
        <Route path="/reservation/last" element={<ReservationConfirmation/>}/>
      </Routes>
    </Router>
  );
}

export default App;
