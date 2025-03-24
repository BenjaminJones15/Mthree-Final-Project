import React, { useState } from 'react';
import './Login-Signup.css';
import { useNavigate } from 'react-router-dom';
import { FaEye, FaEyeSlash } from 'react-icons/fa';

const Login = () => {
    const navigate = useNavigate();
    const [email, setEmail] = useState('');
    const [clientPassword, setPassword] = useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [message, setMessage] = useState('');

    const handleLogin = async () => {
        if(!email || !clientPassword) {
            return setMessage('Email and Password are required');
        }

        try{
            const response = await fetch('http://localhost:8080/api/login', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ email, clientPassword }),
            });
            
            const result = await response.json();
            if(!response.ok) {
                throw new Error(result);
            }
            localStorage.setItem('clientId', result.id);
            console.log("Saved clientId:", localStorage.getItem('clientId'));

            navigate('/profile');
            setMessage("Login successful");
        }catch (error) {
            console.error(error)
            setMessage('An error occurred');
        }
    };

    return (
        <div className='container'>
            <div className="header">
                <div className="text">Login</div>
                <div className='underline'></div>
            </div>

            {/* Email Input */}
            <div className="input">
                <img src="" alt="" className="" />
                <input type="text" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)}/>
            </div>

            {/* Password Input with Toggle */}
            <div className="password-container">
                <img src="" alt="" className="" />
                <input 
                    type={showPassword ? "text" : "password"} 
                    placeholder="Password"
                    value={clientPassword}
                    onChange={(e) => setPassword(e.target.value)}
                />
                <button 
                    type="button" 
                    className="password-toggle"
                    onClick={() => setShowPassword(!showPassword)}
                >
                    {showPassword ? <FaEyeSlash /> : <FaEye />}
                </button>
            </div>
            {/* Login Button */}
            <button className="signup-button" onClick={handleLogin}>Login</button>
            {/* Message Display */}
            {message && <div className="message">{message}</div>}

            {/* Submit Buttons */}
            <div className="submit-container">
                <div className="submit">CAN'T SIGN IN?</div>
                <div className="submit" onClick={() => navigate('/signup')}>
                    CREATE ACCOUNT
                </div>
            </div>
        </div>
    );
};


export default Login;