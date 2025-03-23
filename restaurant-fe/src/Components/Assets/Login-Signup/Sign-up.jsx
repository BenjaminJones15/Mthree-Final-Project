import React, { useState } from 'react';
import './Login-Signup.css';
import { FaEye, FaEyeSlash } from 'react-icons/fa';

const SignUp = () => {
    const [showPassword, setShowPassword] = useState(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState(false);

    return (
        <div className='container'>
            <div className="header">
                <div className="text">Sign Up</div>
                <div className='underline'></div>
            </div>

            {/* Email Input */}
            <div className="input">
                <input type="text" placeholder="Email" />
            </div>
            
            {/* Password Input */}
            <div className="password-container">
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

            {/* Confirm Password Input */}
            <div className="password-container">
                <input 
                    type={showConfirmPassword ? "text" : "password"} 
                    placeholder="Confirm Password"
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
            <button className="signup-button">Sign Up</button>
        </div>
    );
};

export default SignUp;
