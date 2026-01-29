import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import authService from '../services/authService';
import './Navbar.css';
import VoiceSearch from './VoiceSearch';
const Navbar = () => {
  const navigate = useNavigate();
  const isAuthenticated = authService.isAuthenticated();
  const currentUser = authService.getCurrentUser();
  const [searchQuery, setSearchQuery] = useState('');

  const handleLogout = () => {
    authService.logout();
    navigate('/login');
  };

  const handleSearch = (e) => {
    e.preventDefault();
    if (searchQuery.trim()) {
      navigate(`/search?q=${encodeURIComponent(searchQuery)}`);
      setSearchQuery('');
    }
  };

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <Link to="/" className="navbar-logo">
          PRAGATI
        </Link>

        {/* Search Bar */}
        <form className="search-form" onSubmit={handleSearch}>
          <input
            type="text"
            placeholder="Search products and services..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="search-input"
          />
          <button type="submit" className="search-btn">🔍</button>
        </form>

        <ul className="navbar-menu">
          <li><Link to="/">Home</Link></li>
          <li><Link to="/products">Products</Link></li>
          <li><Link to="/services">Services</Link></li>

          {!isAuthenticated ? (
            <>
              <li><Link to="/login">Login</Link></li>
              <li><Link to="/register" className="btn-register">Register</Link></li>
            </>
          ) : (
            <>
              <li>
                <Link to="/notifications" className="notifications-link">
                  🔔
                </Link>
              </li>

              {currentUser.role === 'USER' && (
                <>
                  <li><Link to="/cart">🛒</Link></li>
                  <li><Link to="/orders">Orders</Link></li>
                  <li><Link to="/bookings">Bookings</Link></li>
                </>
              )}

              {currentUser.role === 'WOMEN_SELLER' && (
                <li><Link to="/seller/dashboard">Dashboard</Link></li>
              )}

              {currentUser.role === 'ADMIN' && (
                <li><Link to="/admin/dashboard">Admin</Link></li>
              )}

              <li className="user-info">
                <span>{currentUser.name}</span>
              </li>
              <li>
                <button onClick={handleLogout} className="btn-logout">
                  Logout
                </button>
              </li>
            </>
          )}
        </ul>
      </div>
    </nav>
  );
};

export default Navbar;