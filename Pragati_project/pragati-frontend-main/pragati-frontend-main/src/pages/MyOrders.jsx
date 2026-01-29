import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import authService from '../services/authService';
import './MyOrders.css';

const MyOrders = () => {
  const navigate = useNavigate();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [selectedOrder, setSelectedOrder] = useState(null);

  useEffect(() => {
    if (!authService.isAuthenticated()) {
      navigate('/login');
      return;
    }
    fetchOrders();
  }, []);

  const fetchOrders = async () => {
    try {
      setLoading(true);
      const response = await api.get('/orders/my-orders');
      setOrders(response.data);
    } catch (error) {
      console.error('Error fetching orders:', error);
    } finally {
      setLoading(false);
    }
  };

  const viewOrderDetails = (order) => {
    setSelectedOrder(order);
  };

  const closeModal = () => {
    setSelectedOrder(null);
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'PENDING': return '#f39c12';
      case 'CONFIRMED': return '#3498db';
      case 'SHIPPED': return '#9b59b6';
      case 'DELIVERED': return '#27ae60';
      case 'CANCELLED': return '#e74c3c';
      default: return '#95a5a6';
    }
  };

  if (loading) {
    return <div className="loading">Loading your orders...</div>;
  }

  return (
    <div className="my-orders-container">
      <h1>My Orders</h1>

      {orders.length === 0 ? (
        <div className="empty-orders">
          <h2>No orders yet</h2>
          <p>Start shopping and your orders will appear here!</p>
          <button onClick={() => navigate('/products')} className="btn-shop">
            Start Shopping
          </button>
        </div>
      ) : (
        <div className="orders-list">
          {orders.map((order) => (
            <div key={order.id} className="order-card">
              <div className="order-header">
                <div className="order-info">
                  <h3>Order #{order.id}</h3>
                  <p className="order-date">
                    {new Date().toLocaleDateString()}
                  </p>
                </div>
                <div 
                  className="order-status"
                  style={{ backgroundColor: getStatusColor(order.status) }}
                >
                  {order.status}
                </div>
              </div>

              <div className="order-body">
                <div className="order-items">
                  <h4>Items ({order.items?.length || 0})</h4>
                  {order.items?.map((item, index) => (
                    <div key={index} className="order-item">
                      <span>{item.productName}</span>
                      <span>x{item.quantity}</span>
                      <span>₹{item.price}</span>
                    </div>
                  ))}
                </div>

                <div className="order-summary">
                  <div className="summary-row">
                    <span>Total Amount:</span>
                    <span className="total-amount">₹{order.totalAmount}</span>
                  </div>
                  <div className="summary-row">
                    <span>Delivery Address:</span>
                    <span className="address">{order.deliveryAddress}</span>
                  </div>
                  <div className="summary-row">
                    <span>Contact:</span>
                    <span>{order.contactPhone}</span>
                  </div>
                </div>
              </div>

              <div className="order-footer">
                <button 
                  className="btn-view-details"
                  onClick={() => viewOrderDetails(order)}
                >
                  View Details
                </button>
                {order.status === 'PENDING' && (
                  <button className="btn-cancel-order">
                    Cancel Order
                  </button>
                )}
                <button className="btn-track-order">
                  Track Order
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Order Details Modal */}
      {selectedOrder && (
        <div className="modal-overlay" onClick={closeModal}>
          <div className="modal-content" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Order Details - #{selectedOrder.id}</h2>
              <button className="btn-close" onClick={closeModal}>×</button>
            </div>

            <div className="modal-body">
              <div className="detail-section">
                <h3>Order Status</h3>
                <div 
                  className="status-badge"
                  style={{ backgroundColor: getStatusColor(selectedOrder.status) }}
                >
                  {selectedOrder.status}
                </div>
              </div>

              <div className="detail-section">
                <h3>Items</h3>
                {selectedOrder.items?.map((item, index) => (
                  <div key={index} className="detail-item">
                    <div className="item-info">
                      <p className="item-name">{item.productName}</p>
                      <p className="item-quantity">Quantity: {item.quantity}</p>
                    </div>
                    <p className="item-price">₹{item.price * item.quantity}</p>
                  </div>
                ))}
              </div>

              <div className="detail-section">
                <h3>Delivery Information</h3>
                <p><strong>Address:</strong> {selectedOrder.deliveryAddress}</p>
                <p><strong>Contact:</strong> {selectedOrder.contactPhone}</p>
              </div>

              <div className="detail-section">
                <h3>Payment Summary</h3>
                <div className="payment-row">
                  <span>Subtotal:</span>
                  <span>₹{selectedOrder.totalAmount}</span>
                </div>
                <div className="payment-row">
                  <span>Delivery:</span>
                  <span className="free">FREE</span>
                </div>
                <div className="payment-row total">
                  <span>Total:</span>
                  <span>₹{selectedOrder.totalAmount}</span>
                </div>
              </div>
            </div>

            <div className="modal-footer">
              <button className="btn-download-invoice">
                Download Invoice
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default MyOrders;