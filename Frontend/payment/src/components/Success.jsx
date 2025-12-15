import React from 'react';
import { Link } from 'react-router-dom';

const Success = () => {
    return (
        <div style={{ textAlign: 'center', marginTop: '50px' }}>
            <h1 style={{ color: 'green' }}>Payment Successful! 🎉</h1>
            <p>Thank you for your purchase.</p>
            <Link to="/">Go back</Link>
        </div>
    );
};

export default Success;