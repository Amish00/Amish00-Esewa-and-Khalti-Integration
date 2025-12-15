import React from 'react';
import { Link } from 'react-router-dom';

const Failure = () => {
    return (
        <div style={{ textAlign: 'center', marginTop: '50px' }}>
            <h1 style={{ color: 'red' }}>Payment Failed ❌</h1>
            <p>Please try again.</p>
            <Link to="/">Go back</Link>
        </div>
    );
};

export default Failure;