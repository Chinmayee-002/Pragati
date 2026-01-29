import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, useLocation } from 'react-router-dom';
import api from '../services/api';
import authService from '../services/authService';
import './ServiceBooking.css';

const ServiceBooking = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  const [service, setService] = useState(location.state?.service || null);
  const [bookingData, setBookingData] = useState({
    bookingDate: '',
    serviceAddress: '',
    contactPhone: '',
    notes: '',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!authService.isAuthenticated()) {
      navigate('/login');
      return;
    }
    
    // Only fetch if service data is not passed through location state
    if (!service) {
      fetchService();
    }
  }, [id, service, navigate]);

  const fetchService = async () => {
    try {
      const response = await api.get(`/services/${id}`);
      setService(response.data);
    } catch (err) {
      setError('Failed to load service details');
      console.error(err);
    }
  };

  const handleChange = (e) => {
    setBookingData({
      ...bookingData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      const payload = {
        serviceId: parseInt(id),
        bookingDate: bookingData.bookingDate,
        serviceAddress: bookingData.serviceAddress,
        contactPhone: bookingData.contactPhone,
        notes: bookingData.notes,
      };

      await api.post('/bookings', payload);
      alert('Booking created successfully!');
      navigate('/bookings');
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create booking');
    } finally {
      setLoading(false);
    }
  };

  if (!service) {
    return <div className="loading">Loading...</div>;
  }

  return (
    <div className="booking-container">
      <h1>Book Service</h1>

      <div className="booking-content">
        <div className="service-summary">
          <img 
            src={service.imageUrl || 'https://via.placeholder.com/300'} 
            alt={service.name}
          />
          <h2>{service.name}</h2>
          <p className="category">{service.category}</p>
          <p className="description">{service.description}</p>
          <div className="price">₹{service.price}</div>
          <div className="provider">Provider: {service.providerName}</div>
          {service.durationHours && (
            <div className="duration">Duration: {service.durationHours} hours</div>
          )}
        </div>

        <div className="booking-form-section">
          <h2>Booking Details</h2>
          
          {error && <div className="error-message">{error}</div>}

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Booking Date *</label>
              <input
                type="date"
                name="bookingDate"
                value={bookingData.bookingDate}
                onChange={handleChange}
                min={new Date().toISOString().split('T')[0]}
                required
              />
            </div>

            <div className="form-group">
              <label>Service Address *</label>
              <textarea
                name="serviceAddress"
                value={bookingData.serviceAddress}
                onChange={handleChange}
                placeholder="Enter the address where service is required"
                rows="3"
                required
              />
            </div>

            <div className="form-group">
              <label>Contact Phone *</label>
              <input
                type="tel"
                name="contactPhone"
                value={bookingData.contactPhone}
                onChange={handleChange}
                placeholder="Enter your contact number"
                required
              />
            </div>

            <div className="form-group">
              <label>Special Instructions (Optional)</label>
              <textarea
                name="notes"
                value={bookingData.notes}
                onChange={handleChange}
                placeholder="Any special requirements or notes"
                rows="4"
              />
            </div>

            <div className="total-amount">
              <span>Total Amount:</span>
              <span className="amount">₹{service.price}</span>
            </div>

            <button type="submit" className="btn-confirm-booking" disabled={loading}>
              {loading ? 'Booking...' : 'Confirm Booking'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
};

export default ServiceBooking;