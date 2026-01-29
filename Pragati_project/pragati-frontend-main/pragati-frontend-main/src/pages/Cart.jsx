import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import authService from '../services/authService';
import './Cart.css';

const Cart = () => {
  const navigate = useNavigate();
  const [cartItems, setCartItems] = useState([]);
  const [orderDetails, setOrderDetails] = useState({
    deliveryAddress: '',
    contactPhone: '',
  });
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!authService.isAuthenticated()) {
      navigate('/login');
      return;
    }
    
    loadCart();
    
    // Pre-fill user details
    const user = authService.getCurrentUser();
    setOrderDetails({
      deliveryAddress: '',
      contactPhone: '',
    });
  }, []);

  const loadCart = () => {
    const cart = JSON.parse(localStorage.getItem('cart') || '[]');
    setCartItems(cart);
  };

  const updateQuantity = (productId, newQuantity) => {
    if (newQuantity < 1) return;
    
    const updatedCart = cartItems.map(item =>
      item.productId === productId
        ? { ...item, quantity: newQuantity }
        : item
    );
    
    setCartItems(updatedCart);
    localStorage.setItem('cart', JSON.stringify(updatedCart));
  };

  const removeItem = (productId) => {
    const updatedCart = cartItems.filter(item => item.productId !== productId);
    setCartItems(updatedCart);
    localStorage.setItem('cart', JSON.stringify(updatedCart));
  };

  const calculateTotal = () => {
    return cartItems.reduce((total, item) => total + (item.price * item.quantity), 0);
  };

  const handlePlaceOrder = async () => {
    if (!orderDetails.deliveryAddress || !orderDetails.contactPhone) {
      alert('Please fill in all delivery details');
      return;
    }

    if (cartItems.length === 0) {
      alert('Your cart is empty');
      return;
    }

    setLoading(true);

    try {
      const orderData = {
        items: cartItems.map(item => ({
          productId: item.productId,
          quantity: item.quantity,
        })),
        deliveryAddress: orderDetails.deliveryAddress,
        contactPhone: orderDetails.contactPhone,
      };

      await api.post('/orders', orderData);
      
      // Clear cart
      localStorage.removeItem('cart');
      setCartItems([]);
      
      alert('Order placed successfully!');
      navigate('/orders');
    } catch (error) {
      console.error('Order failed:', error);
      alert(error.response?.data?.message || 'Failed to place order');
    } finally {
      setLoading(false);
    }
  };

  if (cartItems.length === 0) {
    return (
      <div className="empty-cart">
        <h2>Your cart is empty</h2>
        <button onClick={() => navigate('/products')} className="btn-continue-shopping">
          Continue Shopping
        </button>
      </div>
    );
  }

  return (
    <div className="cart-container">
      <h1>Shopping Cart</h1>

      <div className="cart-content">
        <div className="cart-items">
          {cartItems.map((item) => (
            <div key={item.productId} className="cart-item">
              <img 
                src={item.imageUrl || 'https://via.placeholder.com/100'} 
                alt={item.productName}
              />
              
              <div className="item-details">
                <h3>{item.productName}</h3>
                <p className="item-price">₹{item.price}</p>
              </div>

              <div className="quantity-controls">
                <button onClick={() => updateQuantity(item.productId, item.quantity - 1)}>
                  -
                </button>
                <span>{item.quantity}</span>
                <button onClick={() => updateQuantity(item.productId, item.quantity + 1)}>
                  +
                </button>
              </div>

              <div className="item-total">
                ₹{item.price * item.quantity}
              </div>

              <button 
                className="btn-remove"
                onClick={() => removeItem(item.productId)}
              >
                Remove
              </button>
            </div>
          ))}
        </div>

        <div className="order-summary">
          <h2>Order Summary</h2>
          
          <div className="delivery-details">
            <h3>Delivery Details</h3>
            
            <div className="form-group">
              <label>Delivery Address *</label>
              <textarea
                value={orderDetails.deliveryAddress}
                onChange={(e) => setOrderDetails({
                  ...orderDetails,
                  deliveryAddress: e.target.value
                })}
                placeholder="Enter your complete address"
                rows="3"
                required
              />
            </div>

            <div className="form-group">
              <label>Contact Phone *</label>
              <input
                type="tel"
                value={orderDetails.contactPhone}
                onChange={(e) => setOrderDetails({
                  ...orderDetails,
                  contactPhone: e.target.value
                })}
                placeholder="Enter your phone number"
                required
              />
            </div>
          </div>

          <div className="price-details">
            <div className="price-row">
              <span>Subtotal:</span>
              <span>₹{calculateTotal()}</span>
            </div>
            <div className="price-row">
              <span>Delivery:</span>
              <span>FREE</span>
            </div>
            <div className="price-row total">
              <span>Total:</span>
              <span>₹{calculateTotal()}</span>
            </div>
          </div>

          <button 
            className="btn-place-order"
            onClick={handlePlaceOrder}
            disabled={loading}
          >
            {loading ? 'Placing Order...' : 'Place Order'}
          </button>
        </div>
      </div>
    </div>
  );
};

export default Cart;