import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import api from '../services/api';
import authService from '../services/authService';
import './ProductDetails.css';

const ProductDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [product, setProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  
  // Reviews state
  const [reviews, setReviews] = useState([]);
  const [ratingSummary, setRatingSummary] = useState({ averageRating: 0, totalReviews: 0 });
  const [showReviewForm, setShowReviewForm] = useState(false);
  const [reviewForm, setReviewForm] = useState({ rating: 5, comment: '' });

  useEffect(() => {
    fetchProduct();
    fetchReviews();
    fetchRatingSummary();
  }, [id]);

  const fetchProduct = async () => {
    try {
      setLoading(true);
      const response = await api.get(`/products/${id}`);
      setProduct(response.data);
    } catch (err) {
      setError('Failed to load product details');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  const fetchReviews = async () => {
    try {
      const response = await api.get(`/reviews/product/${id}`);
      setReviews(response.data);
    } catch (err) {
      console.error('Failed to fetch reviews:', err);
    }
  };

  const fetchRatingSummary = async () => {
    try {
      const response = await api.get(`/reviews/product/${id}/summary`);
      setRatingSummary(response.data);
    } catch (err) {
      console.error('Failed to fetch rating summary:', err);
    }
  };

  const handleAddReview = async (e) => {
    e.preventDefault();
    
    if (!authService.isAuthenticated()) {
      navigate('/login');
      return;
    }

    try {
      await api.post('/reviews', {
        productId: parseInt(id),
        rating: reviewForm.rating,
        comment: reviewForm.comment
      });
      
      alert('Review submitted successfully!');
      setShowReviewForm(false);
      setReviewForm({ rating: 5, comment: '' });
      fetchReviews();
      fetchRatingSummary();
    } catch (error) {
      alert(error.response?.data?.message || 'Failed to submit review');
    }
  };

  const handleDeleteReview = async (reviewId) => {
    if (window.confirm('Are you sure you want to delete this review?')) {
      try {
        await api.delete(`/reviews/${reviewId}`);
        alert('Review deleted successfully!');
        fetchReviews();
        fetchRatingSummary();
      } catch (error) {
        alert('Failed to delete review');
      }
    }
  };

  const handleAddToCart = () => {
    if (!authService.isAuthenticated()) {
      navigate('/login');
      return;
    }

    const cart = JSON.parse(localStorage.getItem('cart') || '[]');
    const existingItem = cart.find(item => item.productId === product.id);
    
    if (existingItem) {
      existingItem.quantity += quantity;
    } else {
      cart.push({
        productId: product.id,
        productName: product.name,
        price: product.price,
        quantity: quantity,
        imageUrl: product.imageUrl,
      });
    }
    
    localStorage.setItem('cart', JSON.stringify(cart));
    alert('Product added to cart!');
    navigate('/cart');
  };

  const handleBuyNow = () => {
    if (!authService.isAuthenticated()) {
      navigate('/login');
      return;
    }
    handleAddToCart();
  };

  const renderStars = (rating) => {
    return [...Array(5)].map((_, index) => (
      <span key={index} className={index < rating ? 'star filled' : 'star'}>
        ★
      </span>
    ));
  };

  if (loading) {
    return <div className="loading">Loading...</div>;
  }

  if (error || !product) {
    return <div className="error">{error || 'Product not found'}</div>;
  }

  const currentUser = authService.getCurrentUser();

  return (
    <div className="product-details-container">
      <div className="product-details-card">
        <div className="product-image-section">
          <img 
            src={product.imageUrl || 'https://via.placeholder.com/500'} 
            alt={product.name}
          />
        </div>

        <div className="product-info-section">
          <h1>{product.name}</h1>
          <p className="category">Category: {product.category}</p>
          
          {/* Rating Summary */}
          <div className="rating-summary">
            <div className="stars-display">
              {renderStars(Math.round(ratingSummary.averageRating))}
            </div>
            <span className="rating-text">
              {ratingSummary.averageRating.toFixed(1)} ({ratingSummary.totalReviews} reviews)
            </span>
          </div>

          <div className="price">₹{product.price}</div>
          
          <div className="seller-info">
            <strong>Seller:</strong> {product.sellerName}
          </div>

          <div className="stock-info">
            {product.stock > 0 ? (
              <span className="in-stock">In Stock ({product.stock} available)</span>
            ) : (
              <span className="out-of-stock">Out of Stock</span>
            )}
          </div>

          <div className="description">
            <h3>Description</h3>
            <p>{product.description || 'No description available.'}</p>
          </div>

          {product.stock > 0 && (
            <div className="action-section">
              <div className="quantity-selector">
                <label>Quantity:</label>
                <input
                  type="number"
                  min="1"
                  max={product.stock}
                  value={quantity}
                  onChange={(e) => setQuantity(parseInt(e.target.value))}
                />
              </div>

              <div className="action-buttons">
                <button className="btn-add-cart" onClick={handleAddToCart}>
                  Add to Cart
                </button>
                <button className="btn-buy-now" onClick={handleBuyNow}>
                  Buy Now
                </button>
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Reviews Section */}
      <div className="reviews-section">
        <div className="reviews-header">
          <h2>Customer Reviews ({ratingSummary.totalReviews})</h2>
          {authService.isAuthenticated() && (
            <button 
              className="btn-write-review"
              onClick={() => setShowReviewForm(!showReviewForm)}
            >
              {showReviewForm ? 'Cancel' : 'Write a Review'}
            </button>
          )}
        </div>

        {/* Review Form */}
        {showReviewForm && (
          <div className="review-form">
            <h3>Write Your Review</h3>
            <form onSubmit={handleAddReview}>
              <div className="form-group">
                <label>Rating *</label>
                <div className="star-rating">
                  {[1, 2, 3, 4, 5].map((star) => (
                    <span
                      key={star}
                      className={star <= reviewForm.rating ? 'star filled clickable' : 'star clickable'}
                      onClick={() => setReviewForm({ ...reviewForm, rating: star })}
                    >
                      ★
                    </span>
                  ))}
                </div>
              </div>

              <div className="form-group">
                <label>Your Review</label>
                <textarea
                  value={reviewForm.comment}
                  onChange={(e) => setReviewForm({ ...reviewForm, comment: e.target.value })}
                  placeholder="Share your experience with this product..."
                  rows="4"
                />
              </div>

              <button type="submit" className="btn-submit-review">
                Submit Review
              </button>
            </form>
          </div>
        )}

        {/* Reviews List */}
        <div className="reviews-list">
          {reviews.length > 0 ? (
            reviews.map((review) => (
              <div key={review.id} className="review-card">
                <div className="review-header">
                  <div>
                    <strong>{review.userName}</strong>
                    <div className="review-stars">
                      {renderStars(review.rating)}
                    </div>
                  </div>
                  <div className="review-actions">
                    <span className="review-date">
                      {new Date(review.createdAt).toLocaleDateString()}
                    </span>
                    {currentUser && currentUser.name === review.userName && (
                      <button
                        className="btn-delete-review"
                        onClick={() => handleDeleteReview(review.id)}
                      >
                        Delete
                      </button>
                    )}
                  </div>
                </div>
                {review.comment && (
                  <p className="review-comment">{review.comment}</p>
                )}
              </div>
            ))
          ) : (
            <p className="no-reviews">No reviews yet. Be the first to review this product!</p>
          )}
        </div>
      </div>
    </div>
  );
};

export default ProductDetails;