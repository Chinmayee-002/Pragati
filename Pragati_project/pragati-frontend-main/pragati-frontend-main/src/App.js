import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar';
import ProtectedRoute from './components/ProtectedRoute';
import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';
import ProductDetails from './pages/ProductDetails';
import Cart from './pages/Cart';
import MyOrders from './pages/MyOrders';  // NEW
import MyBookings from './pages/MyBookings';  // NEW
import ServiceBooking from './pages/ServiceBooking';
import SellerDashboard from './pages/SellerDashboard';
import AdminDashboard from './pages/AdminDashboard';
import Notifications from './pages/Notifications';  // NEW
import SearchResults from './pages/SearchResults';
import AllProducts from './pages/AllProducts';
import AllServices from './pages/AllServices';
import ChatBot from './pages/ChatBot';
import './App.css';

function App() {
  return (
    <Router>
      <div className="App">
        <Navbar />
        <Routes>
          {/* Public Routes */}
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/products" element={<AllProducts />} />
          <Route path="/products/:id" element={<ProductDetails />} />
          <Route path="/services" element={<AllServices />} />
          <Route path="/search" element={<SearchResults />} />
          {/* Protected User Routes */}
          <Route
            path="/cart"
            element={
              <ProtectedRoute roles={['USER', 'ADMIN']}>
                <Cart />
              </ProtectedRoute>
            }
          />
          <Route
            path="/orders"
            element={
              <ProtectedRoute roles={['USER', 'ADMIN']}>
                <MyOrders />
              </ProtectedRoute>
            }
          />
          <Route
            path="/bookings"
            element={
              <ProtectedRoute roles={['USER', 'ADMIN']}>
                <MyBookings />
              </ProtectedRoute>
            }
          />
          <Route
            path="/notifications"
            element={
              <ProtectedRoute>
                <Notifications />
              </ProtectedRoute>
            }
          />
          <Route
            path="/services/:id/book"
            element={
              <ProtectedRoute roles={['USER', 'ADMIN']}>
                <ServiceBooking />
              </ProtectedRoute>
            }
          />

          {/* Protected Seller Routes */}
          <Route
            path="/seller/dashboard"
            element={
              <ProtectedRoute roles={['WOMEN_SELLER']}>
                <SellerDashboard />
              </ProtectedRoute>
            }
          />

          {/* Protected Admin Routes */}
          <Route
            path="/admin/dashboard"
            element={
              <ProtectedRoute roles={['ADMIN']}>
                <AdminDashboard />
              </ProtectedRoute>
            }
          />
        </Routes>
        <ChatBot />
      </div>
    </Router>
  );
}

export default App;