import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import ProductCard from '../components/ProductCard';
import ServiceCard from '../components/ServiceCard';
import './Home.css';

const Home = () => {
  const [products, setProducts] = useState([]);
  const [services, setServices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      setLoading(true);
      const [productsRes, servicesRes] = await Promise.all([
        api.get('/products'),
        api.get('/services'),
      ]);
      
      setProducts(productsRes.data.slice(0, 6)); // Show first 6 products
      setServices(servicesRes.data.slice(0, 6)); // Show first 6 services
    } catch (err) {
      setError('Failed to load data');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  if (error) {
    return <div className="error">{error}</div>;
  }

  return (
    <div className="home-container">
      {/* Hero Section */}
      <section className="hero-section">
        <div className="hero-content">
          <h1>Welcome to PRAGATI</h1>
          <p>Empowering Local Women Through E-Commerce</p>
          <div className="hero-buttons">
            <Link to="/products" className="btn btn-primary">
              Browse Products
            </Link>
            <Link to="/services" className="btn btn-secondary">
              Explore Services
            </Link>
          </div>
        </div>
      </section>

      {/* Products Section */}
      <section className="section">
        <div className="section-header">
          <h2>Featured Products</h2>
          <Link to="/products" className="view-all">View All →</Link>
        </div>
        <div className="product-grid">
          {products.length > 0 ? (
            products.map((product) => (
              <ProductCard key={product.id} product={product} />
            ))
          ) : (
            <p className="no-items">No products available</p>
          )}
        </div>
      </section>

      {/* Services Section */}
      <section className="section">
        <div className="section-header">
          <h2>Available Services</h2>
          <Link to="/services" className="view-all">View All →</Link>
        </div>
        <div className="service-grid">
          {services.length > 0 ? (
            services.map((service) => (
              <ServiceCard key={service.id} service={service} />
            ))
          ) : (
            <p className="no-items">No services available</p>
          )}
        </div>
      </section>

      {/* About Section */}
      <section className="about-section">
        <h2>About PRAGATI</h2>
        <p>
          PRAGATI is a platform dedicated to empowering local women entrepreneurs
          by providing them a marketplace to sell their handmade products and offer
          professional services. We believe in women empowerment and supporting
          local businesses.
        </p>
      </section>
    </div>
  );
};

export default Home;