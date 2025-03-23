import React, { useState } from 'react';
import './Login-Signup.css';
import { useNavigate } from 'react-router-dom';
import { FaEye, FaEyeSlash } from 'react-icons/fa';

const Login = () => {
    const navigate = useNavigate();
    const [showPassword, setShowPassword] = useState(false);

    return (
        <div className='container'>
            <div className="header">
                <div className="text">Login</div>
                <div className='underline'></div>
            </div>

            {/* Email Input */}
            <div className="input">
                <img src="" alt="" className="" />
                <input type="text" placeholder="Email" />
            </div>

            {/* Password Input with Toggle */}
            <div className="password-container">
                <img src="" alt="" className="" />
                <input 
                    type={showPassword ? "text" : "password"} 
                    placeholder="Password"
                />
                <button 
                    type="button" 
                    className="password-toggle"
                    onClick={() => setShowPassword(!showPassword)}
                >
                    {showPassword ? <FaEyeSlash /> : <FaEye />}
                </button>
            </div>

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