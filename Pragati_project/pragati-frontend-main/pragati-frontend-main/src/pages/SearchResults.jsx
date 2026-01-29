import React, { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import api from '../services/api';
import ProductCard from '../components/ProductCard';
import ServiceCard from '../components/ServiceCard';
import './SearchResults.css';

const SearchResults = () => {
  const [searchParams] = useSearchParams();
  const query = searchParams.get('q');
  const [products, setProducts] = useState([]);
  const [services, setServices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('all');

  useEffect(() => {
    if (query) {
      searchAll();
    }
  }, [query]);

  const searchAll = async () => {
    setLoading(true);
    try {
      const [productsRes, servicesRes] = await Promise.all([
        api.get(`/products/search?name=${query}`),
        api.get(`/services/search?name=${query}`)
      ]);
      
      setProducts(productsRes.data);
      setServices(servicesRes.data);
    } catch (error) {
      console.error('Search failed:', error);
    } finally {
      setLoading(false);
    }
  };

  const totalResults = products.length + services.length;

  if (loading) {
    return <div className="loading">Searching...</div>;
  }

  return (
    <div className="search-results-container">
      <h1>Search Results for "{query}"</h1>
      <p className="results-count">{totalResults} results found</p>

      <div className="search-tabs">
        <button
          className={activeTab === 'all' ? 'tab active' : 'tab'}
          onClick={() => setActiveTab('all')}
        >
          All ({totalResults})
        </button>
        <button
          className={activeTab === 'products' ? 'tab active' : 'tab'}
          onClick={() => setActiveTab('products')}
        >
          Products ({products.length})
        </button>
        <button
          className={activeTab === 'services' ? 'tab active' : 'tab'}
          onClick={() => setActiveTab('services')}
        >
          Services ({services.length})
        </button>
      </div>

      <div className="search-results">
        {activeTab === 'all' || activeTab === 'products' ? (
          <>
            {products.length > 0 && (
              <div className="results-section">
                <h2>Products</h2>
                <div className="results-grid">
                  {products.map(product => (
                    <ProductCard key={product.id} product={product} />
                  ))}
                </div>
              </div>
            )}
          </>
        ) : null}

        {activeTab === 'all' || activeTab === 'services' ? (
          <>
            {services.length > 0 && (
              <div className="results-section">
                <h2>Services</h2>
                <div className="results-grid">
                  {services.map(service => (
                    <ServiceCard key={service.id} service={service} />
                  ))}
                </div>
              </div>
            )}
          </>
        ) : null}

        {totalResults === 0 && (
          <div className="no-results">
            <h2>No results found</h2>
            <p>Try searching with different keywords</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default SearchResults;