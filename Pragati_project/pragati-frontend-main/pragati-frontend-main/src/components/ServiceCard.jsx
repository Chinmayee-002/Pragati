import React from 'react';
import { Link } from 'react-router-dom';
import './ServiceCard.css';

const ServiceCard = ({ service }) => {
  return (
    <div className="service-card">
      <div className="service-image">
        <img 
          src={service.imageUrl || 'https://via.placeholder.com/300'} 
          alt={service.name}
        />
      </div>
      
      <div className="service-info">
        <h3>{service.name}</h3>
        <p className="service-category">{service.category}</p>
        <p className="service-description">
          {service.description?.substring(0, 100)}
          {service.description?.length > 100 && '...'}
        </p>
        
        <div className="service-details">
          {service.durationHours && (
            <span className="duration">⏱ {service.durationHours} hours</span>
          )}
        </div>
        
        <div className="service-footer">
          <div className="service-price">₹{service.price}</div>
          <div className="service-provider">By: {service.providerName}</div>
        </div>
        
        <Link 
          to={`/services/${service.id}/book`} 
          state={{ service }}
          className="btn-book-service"
        >
          Book Now
        </Link>
      </div>
    </div>
  );
};

export default ServiceCard;