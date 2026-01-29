import React from 'react';
import { Link } from 'react-router-dom';
import './ProductCard.css';

const ProductCard = ({ product }) => {
  return (
    <div className="product-card">
      <div className="product-image">
        <img 
          src={product.imageUrl || 'https://via.placeholder.com/300'} 
          alt={product.name}
        />
        {product.stock === 0 && (
          <div className="out-of-stock">Out of Stock</div>
        )}
      </div>
      
      <div className="product-info">
        <h3>{product.name}</h3>
        <p className="product-category">{product.category}</p>
        <p className="product-description">
          {product.description?.substring(0, 100)}
          {product.description?.length > 100 && '...'}
        </p>
        
        <div className="product-footer">
          <div className="product-price">₹{product.price}</div>
          <div className="product-seller">By: {product.sellerName}</div>
        </div>
        
        <Link to={`/products/${product.id}`} className="btn-view-details">
          View Details
        </Link>
      </div>
    </div>
  );
};

export default ProductCard;