import React, { useState } from 'react';
import axios from 'axios';

const PaymentForm = () => {
    const [amount, setAmount] = useState(100);
    const [gateway, setGateway] = useState('esewa');
    const [loading, setLoading] = useState(false);

    const handlePayment = async () => {
        setLoading(true);
        try {
            // 1. Ask Backend to prepare payment
            const response = await axios.post('http://localhost:8080/api/payment/initiate', {
                gateway: gateway,
                amount: amount,
                userId: "USER_123" // Example User ID
            });

            const data = response.data;

            // 2. Handle eSewa (Needs a Form Submit)
            if (data.gateway === 'esewa') {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = data.url;

                // Add all params returned by backend as hidden inputs
                Object.keys(data.params).forEach(key => {
                    const input = document.createElement('input');
                    input.type = 'hidden';
                    input.name = key;
                    input.value = data.params[key];
                    form.appendChild(input);
                });

                document.body.appendChild(form);
                form.submit();
            } 
            // 3. Handle Khalti (Just a Redirect)
            else if (data.gateway === 'khalti') {
                window.location.href = data.payment_url;
            }

        } catch (error) {
            console.error("Error:", error);
            alert("Payment Init Failed");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div style={{ maxWidth: '400px', margin: '50px auto', padding: '20px', border: '1px solid #ccc', borderRadius: '10px' }}>
            <h2>Choose Payment Method</h2>
            
            <div style={{ marginBottom: '20px' }}>
                <label>
                    <input 
                        type="radio" 
                        value="esewa" 
                        checked={gateway === 'esewa'} 
                        onChange={(e) => setGateway(e.target.value)} 
                    />
                    <span style={{ marginLeft: '10px', color: 'green', fontWeight: 'bold' }}>eSewa</span>
                </label>
                
                <label style={{ marginLeft: '20px' }}>
                    <input 
                        type="radio" 
                        value="khalti" 
                        checked={gateway === 'khalti'} 
                        onChange={(e) => setGateway(e.target.value)} 
                    />
                    <span style={{ marginLeft: '10px', color: 'purple', fontWeight: 'bold' }}>Khalti</span>
                </label>
            </div>

            <div style={{ marginBottom: '20px' }}>
                <label>Amount (NPR): </label>
                <input 
                    type="number" 
                    value={amount} 
                    onChange={(e) => setAmount(e.target.value)} 
                    style={{ padding: '5px', width: '100%' }}
                />
            </div>

            <button 
                onClick={handlePayment} 
                disabled={loading}
                style={{ width: '100%', padding: '10px', backgroundColor: '#007bff', color: 'white', border: 'none', borderRadius: '5px', cursor: 'pointer' }}
            >
                {loading ? 'Processing...' : `Pay with ${gateway.toUpperCase()}`}
            </button>
        </div>
    );
};

export default PaymentForm;