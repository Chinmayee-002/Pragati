import React, { useState, useEffect, useRef } from 'react';
import api from '../services/api';
import './ChatBot.css';

const ChatBot = () => {
  const [isOpen, setIsOpen] = useState(false);
  const [messages, setMessages] = useState([
    {
      type: 'bot',
      text: 'Hi! I\'m PRAGATI AI Assistant. How can I help you today?',
      time: new Date().toLocaleTimeString()
    }
  ]);
  const [inputMessage, setInputMessage] = useState('');
  const [isTyping, setIsTyping] = useState(false);
  const messagesEndRef = useRef(null);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  const quickActions = [
    { label: '🛍️ Browse Products', action: 'browse_products' },
    { label: '💼 Find Services', action: 'find_services' },
    { label: '📦 Track Order', action: 'track_order' },
    { label: '❓ Help', action: 'help' }
  ];

  const handleSendMessage = async () => {
    if (!inputMessage.trim()) return;

    // Add user message
    const userMessage = {
      type: 'user',
      text: inputMessage,
      time: new Date().toLocaleTimeString()
    };
    setMessages(prev => [...prev, userMessage]);
    setInputMessage('');
    setIsTyping(true);

    // Simulate AI response
    setTimeout(() => {
      const botResponse = generateAIResponse(inputMessage);
      setMessages(prev => [...prev, {
        type: 'bot',
        text: botResponse,
        time: new Date().toLocaleTimeString()
      }]);
      setIsTyping(false);
    }, 1000);
  };

  const generateAIResponse = (message) => {
    const lowerMessage = message.toLowerCase();

    // Product recommendations
    if (lowerMessage.includes('product') || lowerMessage.includes('buy')) {
      return 'I can help you find products! We have:\n\n🎨 Handicrafts\n👗 Clothing\n🍲 Food items\n🏺 Home decor\n\nWhat are you interested in?';
    }

    // Service inquiries
    if (lowerMessage.includes('service') || lowerMessage.includes('help')) {
      return 'We offer various services:\n\n🏠 House Cleaning\n👨‍🍳 Cooking\n🧵 Tailoring\n👶 Babysitting\n\nWhich service would you like to know more about?';
    }

    // Order tracking
    if (lowerMessage.includes('order') || lowerMessage.includes('track')) {
      return 'To track your order, please go to "My Orders" section in your dashboard. You\'ll see real-time status updates there!';
    }

    // Pricing questions
    if (lowerMessage.includes('price') || lowerMessage.includes('cost')) {
      return 'Our products range from ₹100 to ₹5000. Services start from ₹300. Would you like to see specific categories?';
    }

    // Seller registration
    if (lowerMessage.includes('sell') || lowerMessage.includes('register seller')) {
      return 'That\'s great! To become a seller:\n\n1. Register with role "Seller"\n2. Wait for admin approval\n3. Start adding products/services\n\nShall I guide you through registration?';
    }

    // Payment questions
    if (lowerMessage.includes('payment') || lowerMessage.includes('pay')) {
      return 'We currently support Cash on Delivery. Online payment integration is coming soon! 💳';
    }

    // Default response with suggestions
    return 'I\'m here to help! You can ask me about:\n\n• Products and categories\n• Available services\n• Order tracking\n• Becoming a seller\n• Pricing information\n\nWhat would you like to know?';
  };

  const handleQuickAction = (action) => {
    let response = '';
    switch (action) {
      case 'browse_products':
        response = 'Great! Check out our products section. We have handicrafts, clothing, food items and more!';
        break;
      case 'find_services':
        response = 'We offer services like house cleaning, cooking, tailoring, and more. What service do you need?';
        break;
      case 'track_order':
        response = 'Please go to "My Orders" to track your orders. You can see real-time updates there!';
        break;
      case 'help':
        response = 'I can help you with products, services, orders, and seller registration. What do you need help with?';
        break;
    }

    setMessages(prev => [...prev, {
      type: 'bot',
      text: response,
      time: new Date().toLocaleTimeString()
    }]);
  };

  return (
    <>
      {/* Floating Chat Button */}
      <button 
        className="chatbot-toggle"
        onClick={() => setIsOpen(!isOpen)}
      >
        {isOpen ? '✕' : '💬'}
      </button>

      {/* Chat Window */}
      {isOpen && (
        <div className="chatbot-window">
          <div className="chatbot-header">
            <div className="chatbot-header-info">
              <div className="chatbot-avatar">🤖</div>
              <div>
                <h3>PRAGATI AI</h3>
                <span className="status">Online</span>
              </div>
            </div>
            <button onClick={() => setIsOpen(false)} className="close-btn">✕</button>
          </div>

          <div className="chatbot-messages">
            {messages.map((msg, index) => (
              <div key={index} className={`message ${msg.type}`}>
                <div className="message-content">
                  <p>{msg.text}</p>
                  <span className="message-time">{msg.time}</span>
                </div>
              </div>
            ))}
            
            {isTyping && (
              <div className="message bot">
                <div className="message-content typing">
                  <div className="typing-indicator">
                    <span></span>
                    <span></span>
                    <span></span>
                  </div>
                </div>
              </div>
            )}
            
            <div ref={messagesEndRef} />
          </div>

          <div className="quick-actions">
            {quickActions.map((action, index) => (
              <button
                key={index}
                className="quick-action-btn"
                onClick={() => handleQuickAction(action.action)}
              >
                {action.label}
              </button>
            ))}
          </div>

          <div className="chatbot-input">
            <input
              type="text"
              placeholder="Type your message..."
              value={inputMessage}
              onChange={(e) => setInputMessage(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && handleSendMessage()}
            />
            <button onClick={handleSendMessage}>Send</button>
          </div>
        </div>
      )}
    </>
  );
};

export default ChatBot;