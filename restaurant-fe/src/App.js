import './App.css';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Login from './Components/Assets/Login-Signup/Login';
import Signup from './Components/Assets/Login-Signup/Sign-up';
import Profile from './Components/Assets/Profile/Profile';
import Menu from './Components/Assets/Menu/Menu';
import Orders from './Components/Assets/Order/Order';
function App() {
  return (
    <Router>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/profile" element={<Profile />} />
        <Route path="/menu" element={<Menu />} />
        <Route path="/orders" element={<Orders />} />
      </Routes>
    </Router>
  );
}

export default App;
