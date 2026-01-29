import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import authService from '../services/authService';
import './MyBookings.css';

const MyBookings = () => {
  const navigate = useNavigate();
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!authService.isAuthenticated()) {
      navigate('/login');
      return;
    }
    fetchBookings();
  }, []);

  const fetchBookings = async () => {
    try {
      setLoading(true);
      setError('');
      const response = await api.get('/bookings/my-bookings');
      setBookings(response.data);
    } catch (error) {
      setError('Failed to load bookings. Please try again later.');
      console.error('Error fetching bookings:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleCancelBooking = async (id) => {
    if (window.confirm('Are you sure you want to cancel this booking?')) {
      try {
        await api.delete(`/bookings/${id}`);
        alert('Booking cancelled successfully!');
        fetchBookings();
      } catch (error) {
        alert('Failed to cancel booking');
      }
    }
  };

  const getStatusColor = (status) => {
    switch (status) {
      case 'PENDING': return '#f39c12';
      case 'CONFIRMED': return '#3498db';
      case 'COMPLETED': return '#27ae60';
      case 'CANCELLED': return '#e74c3c';
      default: return '#95a5a6';
    }
  };

  if (loading) {
    return <div className="loading">Loading your bookings...</div>;
  }

  if (error) {
    return <div className="error-message">{error}</div>;
  }

  return (
    <div className="my-bookings-container">
      <h1>My Service Bookings</h1>

      {bookings.length === 0 ? (
        <div className="empty-bookings">
          <h2>No bookings yet</h2>
          <p>Book a service and your bookings will appear here!</p>
          <button onClick={() => navigate('/services')} className="btn-book">
            Browse Services
          </button>
        </div>
      ) : (
        <div className="bookings-grid">
          {bookings.map((booking) => (
            <div key={booking.id} className="booking-card">
              <div className="booking-header">
                <h3>{booking.serviceName}</h3>
                <div 
                  className="booking-status"
                  style={{ backgroundColor: getStatusColor(booking.status) }}
                >
                  {booking.status}
                </div>
              </div>

              <div className="booking-body">
                <div className="booking-info-row">
                  <span className="label">Provider:</span>
                  <span className="value">{booking.providerName}</span>
                </div>

                <div className="booking-info-row">
                  <span className="label">Date:</span>
                  <span className="value">{booking.bookingDate}</span>
                </div>

                <div className="booking-info-row">
                  <span className="label">Price:</span>
                  <span className="value price">₹{booking.price}</span>
                </div>

                <div className="booking-info-row">
                  <span className="label">Address:</span>
                  <span className="value">{booking.serviceAddress}</span>
                </div>

                <div className="booking-info-row">
                  <span className="label">Contact:</span>
                  <span className="value">{booking.contactPhone}</span>
                </div>

                {booking.notes && (
                  <div className="booking-notes">
                    <span className="label">Notes:</span>
                    <p>{booking.notes}</p>
                  </div>
                )}
              </div>

              <div className="booking-footer">
                {(booking.status === 'PENDING' || booking.status === 'CONFIRMED') && (
                  <button 
                    className="btn-cancel"
                    onClick={() => handleCancelBooking(booking.id)}
                  >
                    Cancel Booking
                  </button>
                )}
                <button className="btn-contact">
                  Contact Provider
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default MyBookings;