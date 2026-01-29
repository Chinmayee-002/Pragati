import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import authService from '../services/authService';
import './AdminDashboard.css';

const AdminDashboard = () => {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('pending');
  const [pendingSellers, setPendingSellers] = useState([]);
  const [allSellers, setAllSellers] = useState([]);
  const [allUsers, setAllUsers] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const user = authService.getCurrentUser();
    if (!user || user.role !== 'ADMIN') {
      navigate('/');
      return;
    }

    fetchData();
  }, [activeTab]);

  const fetchData = async () => {
    setLoading(true);
    try {
      if (activeTab === 'pending') {
        const response = await api.get('/admin/sellers/pending');
        setPendingSellers(response.data);
      } else if (activeTab === 'sellers') {
        const response = await api.get('/admin/sellers');
        setAllSellers(response.data);
      } else if (activeTab === 'users') {
        const response = await api.get('/admin/users');
        setAllUsers(response.data);
      }
    } catch (error) {
      console.error('Error fetching data:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleApproveSeller = async (id) => {
    try {
      await api.put(`/admin/sellers/${id}/approve`);
      alert('Seller approved successfully!');
      fetchData();
    } catch (error) {
      alert('Failed to approve seller');
    }
  };

  const handleRejectSeller = async (id) => {
    if (window.confirm('Are you sure you want to reject this seller?')) {
      try {
        await api.put(`/admin/sellers/${id}/reject`);
        alert('Seller rejected!');
        fetchData();
      } catch (error) {
        alert('Failed to reject seller');
      }
    }
  };

  const handleToggleUserStatus = async (id) => {
    try {
      await api.put(`/admin/users/${id}/toggle-status`);
      alert('User status updated!');
      fetchData();
    } catch (error) {
      alert('Failed to update user status');
    }
  };

  return (
    <div className="admin-dashboard">
      <div className="dashboard-header">
        <h1>Admin Dashboard</h1>
        <p>Manage users and sellers</p>
      </div>

      <div className="dashboard-tabs">
        <button
          className={activeTab === 'pending' ? 'tab active' : 'tab'}
          onClick={() => setActiveTab('pending')}
        >
          Pending Sellers
        </button>
        <button
          className={activeTab === 'sellers' ? 'tab active' : 'tab'}
          onClick={() => setActiveTab('sellers')}
        >
          All Sellers
        </button>
        <button
          className={activeTab === 'users' ? 'tab active' : 'tab'}
          onClick={() => setActiveTab('users')}
        >
          All Users
        </button>
      </div>

      <div className="dashboard-content">
        {loading ? (
          <div className="loading">Loading...</div>
        ) : (
          <>
            {/* PENDING SELLERS */}
            {activeTab === 'pending' && (
              <div className="tab-content">
                <h2>Pending Seller Approvals</h2>
                {pendingSellers.length > 0 ? (
                  <div className="users-table">
                    <table>
                      <thead>
                        <tr>
                          <th>ID</th>
                          <th>Name</th>
                          <th>Email</th>
                          <th>Phone</th>
                          <th>Address</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {pendingSellers.map((seller) => (
                          <tr key={seller.id}>
                            <td>{seller.id}</td>
                            <td>{seller.name}</td>
                            <td>{seller.email}</td>
                            <td>{seller.phone || 'N/A'}</td>
                            <td>{seller.address || 'N/A'}</td>
                            <td>
                              <div className="action-buttons">
                                <button
                                  className="btn-approve"
                                  onClick={() => handleApproveSeller(seller.id)}
                                >
                                  Approve
                                </button>
                                <button
                                  className="btn-reject"
                                  onClick={() => handleRejectSeller(seller.id)}
                                >
                                  Reject
                                </button>
                              </div>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                ) : (
                  <p className="no-items">No pending seller approvals.</p>
                )}
              </div>
            )}

            {/* ALL SELLERS */}
            {activeTab === 'sellers' && (
              <div className="tab-content">
                <h2>All Sellers</h2>
                {allSellers.length > 0 ? (
                  <div className="users-table">
                    <table>
                      <thead>
                        <tr>
                          <th>ID</th>
                          <th>Name</th>
                          <th>Email</th>
                          <th>Phone</th>
                          <th>Status</th>
                          <th>Approved</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {allSellers.map((seller) => (
                          <tr key={seller.id}>
                            <td>{seller.id}</td>
                            <td>{seller.name}</td>
                            <td>{seller.email}</td>
                            <td>{seller.phone || 'N/A'}</td>
                            <td>
                              <span className={`badge ${seller.isActive ? 'active' : 'inactive'}`}>
                                {seller.isActive ? 'Active' : 'Blocked'}
                              </span>
                            </td>
                            <td>
                              <span className={`badge ${seller.isApproved ? 'approved' : 'pending'}`}>
                                {seller.isApproved ? 'Approved' : 'Pending'}
                              </span>
                            </td>
                            <td>
                              <div className="action-buttons">
                                {!seller.isApproved && (
                                  <button
                                    className="btn-approve"
                                    onClick={() => handleApproveSeller(seller.id)}
                                  >
                                    Approve
                                  </button>
                                )}
                                {seller.isApproved && (
                                  <button
                                    className="btn-reject"
                                    onClick={() => handleRejectSeller(seller.id)}
                                  >
                                    Revoke
                                  </button>
                                )}
                                <button
                                  className="btn-toggle"
                                  onClick={() => handleToggleUserStatus(seller.id)}
                                >
                                  {seller.isActive ? 'Block' : 'Unblock'}
                                </button>
                              </div>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                ) : (
                  <p className="no-items">No sellers found.</p>
                )}
              </div>
            )}

            {/* ALL USERS */}
            {activeTab === 'users' && (
              <div className="tab-content">
                <h2>All Users</h2>
                {allUsers.length > 0 ? (
                  <div className="users-table">
                    <table>
                      <thead>
                        <tr>
                          <th>ID</th>
                          <th>Name</th>
                          <th>Email</th>
                          <th>Role</th>
                          <th>Status</th>
                          <th>Actions</th>
                        </tr>
                      </thead>
                      <tbody>
                        {allUsers.map((user) => (
                          <tr key={user.id}>
                            <td>{user.id}</td>
                            <td>{user.name}</td>
                            <td>{user.email}</td>
                            <td>
                              <span className="badge role">{user.role}</span>
                            </td>
                            <td>
                              <span className={`badge ${user.isActive ? 'active' : 'inactive'}`}>
                                {user.isActive ? 'Active' : 'Blocked'}
                              </span>
                            </td>
                            <td>
                              {user.role !== 'ADMIN' && (
                                <button
                                  className="btn-toggle"
                                  onClick={() => handleToggleUserStatus(user.id)}
                                >
                                  {user.isActive ? 'Block' : 'Unblock'}
                                </button>
                              )}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                ) : (
                  <p className="no-items">No users found.</p>
                )}
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
};

export default AdminDashboard;
