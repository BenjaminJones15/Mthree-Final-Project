import React, { useState } from 'react';
import './Login-Signup.css';
import { useNavigate } from 'react-router-dom';
import { FaEye, FaEyeSlash } from 'react-icons/fa';

const SignUp = () => {
    const navigate = useNavigate();
    const [email, setEmail] = useState('');
    const [clientPassword, setPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [clientName, setclientName] = useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);

    const[message, setMessage] = useState('');

    const handleSignUp = async () => {
        if(!email || !clientPassword || !confirmPassword || !clientName) {
            return setMessage('All fields are required');
        }
        if (clientPassword !== confirmPassword) {
            return setMessage('Passwords do not match');
        }

        try{
            const response = await fetch('http://localhost:8080/api/signup', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ clientName, email, clientPassword }),
            });
            const result = await response.text();
            setMessage(result);
            navigate('/login')
        }catch (error) {
            console.error(error)
            setMessage('An error occurred');
        }
    }

    return (
        <div className='container'>
            <div className="header">
                <div className="text">Sign Up</div>
                <div className='underline'></div>
            </div>

            {/* Email Input */}
            <div className="input">
                <input type="text" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)}/>
            </div>
            {/* Name Input */}
            <div className="input">
                <input type="text" placeholder="Name" value={clientName} onChange={(e) => setclientName(e.target.value)}/>
            </div>

            {/* Password Input */}
            <div className="password-container">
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

            {/* Confirm Password Input */}
            <div className="password-container">
                <input 
                    type={showConfirmPassword ? "text" : "password"} 
                    placeholder="Confirm Password"
                    value={confirmPassword}
                    onChange={(e) => setConfirmPassword(e.target.value)}
                />
                <button 
                    type="button" 
                    className="password-toggle"
                    onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                >
                    {showConfirmPassword ? <FaEyeSlash /> : <FaEye />}
                </button>
            </div>

            {/* Sign-Up Button */}
            <button className="signup-button" onClick={handleSignUp}>Sign Up</button>

            {message && <div className="message">{message}</div>}
        </div>
    );
};

export default SignUp;
