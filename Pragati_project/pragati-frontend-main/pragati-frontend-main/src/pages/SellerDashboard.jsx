import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import authService from '../services/authService';
import './SellerDashboard.css';

const SellerDashboard = () => {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('products');
  const [products, setProducts] = useState([]);
  const [services, setServices] = useState([]);
  const [orders, setOrders] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(false);
  const [showAddProduct, setShowAddProduct] = useState(false);
  const [showAddService, setShowAddService] = useState(false);

  const [productForm, setProductForm] = useState({
    name: '',
    description: '',
    price: '',
    category: '',
    stock: '',
    imageUrl: '',
  });

  const [serviceForm, setServiceForm] = useState({
    name: '',
    description: '',
    price: '',
    category: '',
    durationHours: '',
    imageUrl: '',
  });

  useEffect(() => {
    const user = authService.getCurrentUser();
    if (!user || user.role !== 'WOMEN_SELLER') {
      navigate('/');
      return;
    }

    if (!user.isApproved) {
      alert('Your seller account is pending approval from admin.');
      navigate('/');
      return;
    }

    fetchData();
  }, [activeTab]);

  const fetchData = async () => {
    setLoading(true);
    try {
      if (activeTab === 'products') {
        const response = await api.get('/seller/products');
        // Show ALL products including inactive ones
        setProducts(response.data);
      } else if (activeTab === 'services') {
        const response = await api.get('/seller/services');
        setServices(response.data);
      } else if (activeTab === 'orders') {
        const response = await api.get('/seller/orders');
        setOrders(response.data);
      } else if (activeTab === 'bookings') {
        const response = await api.get('/seller/bookings');
        setBookings(response.data);
      }
    } catch (error) {
      console.error('Error fetching data:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleAddProduct = async (e) => {
    e.preventDefault();
    try {
      await api.post('/products', {
        ...productForm,
        price: parseFloat(productForm.price),
        stock: parseInt(productForm.stock)
      });
      alert('Product added successfully!');
      setShowAddProduct(false);
      setProductForm({
        name: '',
        description: '',
        price: '',
        category: '',
        stock: '',
        imageUrl: '',
      });
      fetchData();
    } catch (error) {
      alert(error.response?.data?.message || 'Failed to add product');
    }
  };

  const handleAddService = async (e) => {
    e.preventDefault();
    try {
      await api.post('/services', {
        ...serviceForm,
        price: parseFloat(serviceForm.price),
        durationHours: serviceForm.durationHours ? parseInt(serviceForm.durationHours) : null
      });
      alert('Service added successfully!');
      setShowAddService(false);
      setServiceForm({
        name: '',
        description: '',
        price: '',
        category: '',
        durationHours: '',
        imageUrl: '',
      });
      fetchData();
    } catch (error) {
      alert(error.response?.data?.message || 'Failed to add service');
    }
  };

  const handleDeleteProduct = async (id) => {
    if (window.confirm('Are you sure you want to delete this product?')) {
      try {
        await api.delete(`/products/${id}`);
        alert('Product deleted successfully!');
        fetchData();
      } catch (error) {
        alert('Failed to delete product');
      }
    }
  };

  const handleDeleteService = async (id) => {
    if (window.confirm('Are you sure you want to delete this service?')) {
      try {
        await api.delete(`/services/${id}`);
        alert('Service deleted successfully!');
        fetchData();
      } catch (error) {
        alert('Failed to delete service');
      }
    }
  };

  return (
    <div className="seller-dashboard">
      <div className="dashboard-header">
        <h1>Seller Dashboard</h1>
        <p>Manage your products and services</p>
      </div>

      <div className="dashboard-tabs">
        <button
          className={activeTab === 'products' ? 'tab active' : 'tab'}
          onClick={() => setActiveTab('products')}
        >
          My Products
        </button>
        <button
          className={activeTab === 'services' ? 'tab active' : 'tab'}
          onClick={() => setActiveTab('services')}
        >
          My Services
        </button>
        <button
          className={activeTab === 'orders' ? 'tab active' : 'tab'}
          onClick={() => setActiveTab('orders')}
        >
          Orders
        </button>
        <button
          className={activeTab === 'bookings' ? 'tab active' : 'tab'}
          onClick={() => setActiveTab('bookings')}
        >
          Bookings
        </button>
      </div>

      <div className="dashboard-content">
        {/* PRODUCTS TAB */}
        {activeTab === 'products' && (
          <div className="tab-content">
            <div className="tab-header">
              <h2>My Products</h2>
              <button 
                className="btn-add"
                onClick={() => setShowAddProduct(!showAddProduct)}
              >
                {showAddProduct ? 'Cancel' : '+ Add Product'}
              </button>
            </div>

            {showAddProduct && (
              <div className="add-form">
                <h3>Add New Product</h3>
                <form onSubmit={handleAddProduct}>
                  <div className="form-row">
                    <div className="form-group">
                      <label>Product Name *</label>
                      <input
                        type="text"
                        value={productForm.name}
                        onChange={(e) => setProductForm({...productForm, name: e.target.value})}
                        required
                      />
                    </div>
                    <div className="form-group">
                      <label>Category *</label>
                      <input
                        type="text"
                        value={productForm.category}
                        onChange={(e) => setProductForm({...productForm, category: e.target.value})}
                        placeholder="e.g., Handicraft, Clothing"
                        required
                      />
                    </div>
                  </div>

                  <div className="form-row">
                    <div className="form-group">
                      <label>Price (₹) *</label>
                      <input
                        type="number"
                        value={productForm.price}
                        onChange={(e) => setProductForm({...productForm, price: e.target.value})}
                        min="0"
                        step="0.01"
                        required
                      />
                    </div>
                    <div className="form-group">
                      <label>Stock *</label>
                      <input
                        type="number"
                        value={productForm.stock}
                        onChange={(e) => setProductForm({...productForm, stock: e.target.value})}
                        min="0"
                        required
                      />
                    </div>
                  </div>

                  <div className="form-group">
                    <label>Description</label>
                    <textarea
                      value={productForm.description}
                      onChange={(e) => setProductForm({...productForm, description: e.target.value})}
                      rows="3"
                    />
                  </div>

                  <div className="form-group">
                    <label>Image URL</label>
                    <input
                      type="url"
                      value={productForm.imageUrl}
                      onChange={(e) => setProductForm({...productForm, imageUrl: e.target.value})}
                      placeholder="https://example.com/image.jpg"
                    />
                  </div>

                  <button type="submit" className="btn-submit">Add Product</button>
                </form>
              </div>
            )}

            {loading ? (
              <div className="loading">Loading...</div>
            ) : (
              <div className="items-grid">
                {products.length > 0 ? (
                  products.map((product) => (
                    <div key={product.id} className="item-card">
                      {!product.isActive && (
                        <div className="deleted-badge">DELETED</div>
                      )}
                      <img 
                        src={product.imageUrl || 'https://via.placeholder.com/200'} 
                        alt={product.name}
                        style={{ opacity: product.isActive ? 1 : 0.5 }}
                      />
                      <div className="item-info">
                        <h3>{product.name}</h3>
                        <p className="category">{product.category}</p>
                        <p className="price">₹{product.price}</p>
                        <p className="stock">Stock: {product.stock}</p>
                        <p className={`status ${product.isActive ? 'active' : 'inactive'}`}>
                          {product.isActive ? 'Active' : 'Inactive'}
                        </p>
                        <div className="item-actions">
                          {product.isActive && (
                            <button 
                              className="btn-delete"
                              onClick={() => handleDeleteProduct(product.id)}
                            >
                              Delete
                            </button>
                          )}
                        </div>
                      </div>
                    </div>
                  ))
                ) : (
                  <p className="no-items">No products yet. Add your first product!</p>
                )}
              </div>
            )}
          </div>
        )}

        {/* SERVICES TAB */}
        {activeTab === 'services' && (
          <div className="tab-content">
            <div className="tab-header">
              <h2>My Services</h2>
              <button 
                className="btn-add"
                onClick={() => setShowAddService(!showAddService)}
              >
                {showAddService ? 'Cancel' : '+ Add Service'}
              </button>
            </div>

            {showAddService && (
              <div className="add-form">
                <h3>Add New Service</h3>
                <form onSubmit={handleAddService}>
                  <div className="form-row">
                    <div className="form-group">
                      <label>Service Name *</label>
                      <input
                        type="text"
                        value={serviceForm.name}
                        onChange={(e) => setServiceForm({...serviceForm, name: e.target.value})}
                        required
                      />
                    </div>
                    <div className="form-group">
                      <label>Category *</label>
                      <input
                        type="text"
                        value={serviceForm.category}
                        onChange={(e) => setServiceForm({...serviceForm, category: e.target.value})}
                        placeholder="e.g., Maid, Cooking, Tailoring"
                        required
                      />
                    </div>
                  </div>

                  <div className="form-row">
                    <div className="form-group">
                      <label>Price (₹) *</label>
                      <input
                        type="number"
                        value={serviceForm.price}
                        onChange={(e) => setServiceForm({...serviceForm, price: e.target.value})}
                        min="0"
                        step="0.01"
                        required
                      />
                    </div>
                    <div className="form-group">
                      <label>Duration (hours)</label>
                      <input
                        type="number"
                        value={serviceForm.durationHours}
                        onChange={(e) => setServiceForm({...serviceForm, durationHours: e.target.value})}
                        min="0"
                      />
                    </div>
                  </div>

                  <div className="form-group">
                    <label>Description</label>
                    <textarea
                      value={serviceForm.description}
                      onChange={(e) => setServiceForm({...serviceForm, description: e.target.value})}
                      rows="3"
                    />
                  </div>

                  <div className="form-group">
                    <label>Image URL</label>
                    <input
                      type="url"
                      value={serviceForm.imageUrl}
                      onChange={(e) => setServiceForm({...serviceForm, imageUrl: e.target.value})}
                      placeholder="https://example.com/image.jpg"
                    />
                  </div>

                  <button type="submit" className="btn-submit">Add Service</button>
                </form>
              </div>
            )}

            {loading ? (
              <div className="loading">Loading...</div>
            ) : (
              <div className="items-grid">
                {services.length > 0 ? (
                  services.map((service) => (
                    <div key={service.id} className="item-card">
                      {!service.isActive && (
                        <div className="deleted-badge">DELETED</div>
                      )}
                      <img 
                        src={service.imageUrl || 'https://via.placeholder.com/200'} 
                        alt={service.name}
                        style={{ opacity: service.isActive ? 1 : 0.5 }}
                      />
                      <div className="item-info">
                        <h3>{service.name}</h3>
                        <p className="category">{service.category}</p>
                        <p className="price">₹{service.price}</p>
                        {service.durationHours && (
                          <p className="duration">Duration: {service.durationHours}hrs</p>
                        )}
                        <p className={`status ${service.isActive ? 'active' : 'inactive'}`}>
                          {service.isActive ? 'Active' : 'Inactive'}
                        </p>
                        <div className="item-actions">
                          {service.isActive && (
                            <button 
                              className="btn-delete"
                              onClick={() => handleDeleteService(service.id)}
                            >
                              Delete
                            </button>
                          )}
                        </div>
                      </div>
                    </div>
                  ))
                ) : (
                  <p className="no-items">No services yet. Add your first service!</p>
                )}
              </div>
            )}
          </div>
        )}

        {/* ORDERS TAB */}
        {activeTab === 'orders' && (
          <div className="tab-content">
            <h2>Product Orders</h2>
            {loading ? (
              <div className="loading">Loading...</div>
            ) : orders.length > 0 ? (
              <div className="orders-list">
                {orders.map((order) => (
                  <div key={order.id} className="order-card">
                    <div className="order-header">
                      <span className="order-id">Order #{order.id}</span>
                      <span className={`status ${order.status.toLowerCase()}`}>
                        {order.status}
                      </span>
                    </div>
                    <div className="order-details">
                      <p><strong>Total:</strong> ₹{order.totalAmount}</p>
                      <p><strong>Items:</strong> {order.items?.length || 0}</p>
                      <p><strong>Address:</strong> {order.deliveryAddress}</p>
                      <p><strong>Phone:</strong> {order.contactPhone}</p>
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <p className="no-items">No orders yet.</p>
            )}
          </div>
        )}

        {/* BOOKINGS TAB */}
        {activeTab === 'bookings' && (
          <div className="tab-content">
            <h2>Service Bookings</h2>
            {loading ? (
              <div className="loading">Loading...</div>
            ) : bookings.length > 0 ? (
              <div className="bookings-list">
                {bookings.map((booking) => (
                  <div key={booking.id} className="booking-card">
                    <div className="booking-header">
                      <span className="booking-id">Booking #{booking.id}</span>
                      <span className={`status ${booking.status.toLowerCase()}`}>
                        {booking.status}
                      </span>
                    </div>
                    <div className="booking-details">
                      <p><strong>Service:</strong> {booking.serviceName}</p>
                      <p><strong>Date:</strong> {booking.bookingDate}</p>
                      <p><strong>Price:</strong> ₹{booking.price}</p>
                      <p><strong>Address:</strong> {booking.serviceAddress}</p>
                      <p><strong>Phone:</strong> {booking.contactPhone}</p>
                      {booking.notes && (
                        <p><strong>Notes:</strong> {booking.notes}</p>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            ) : (
              <p className="no-items">No bookings yet.</p>
            )}
          </div>
        )}
      </div>
    </div>
  );
};

export default SellerDashboard;