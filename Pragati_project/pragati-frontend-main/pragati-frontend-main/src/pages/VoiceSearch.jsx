import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import './VoiceSearch.css';

const VoiceSearch = () => {
  const navigate = useNavigate();
  const [isListening, setIsListening] = useState(false);
  const [transcript, setTranscript] = useState('');

  const startVoiceSearch = () => {
    if (!('webkitSpeechRecognition' in window)) {
      alert('Voice search is not supported in your browser. Please use Chrome.');
      return;
    }

    const recognition = new window.webkitSpeechRecognition();
    recognition.continuous = false;
    recognition.interimResults = false;
    recognition.lang = 'en-US';

    recognition.onstart = () => {
      setIsListening(true);
    };

    recognition.onresult = (event) => {
      const speechResult = event.results[0][0].transcript;
      setTranscript(speechResult);
      navigate(`/search?q=${encodeURIComponent(speechResult)}`);
    };

    recognition.onerror = (event) => {
      console.error('Speech recognition error:', event.error);
      setIsListening(false);
    };

    recognition.onend = () => {
      setIsListening(false);
    };

    recognition.start();
  };

  return (
    <button 
      className={`voice-search-btn ${isListening ? 'listening' : ''}`}
      onClick={startVoiceSearch}
      title="Voice Search"
    >
      {isListening ? '🎤 Listening...' : '🎤'}
    </button>
  );
};

export default VoiceSearch;