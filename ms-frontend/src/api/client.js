import axios from 'axios';
import { useAuth } from '../context/AuthContext';

// Create axios instance with default config
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add request interceptor to include auth token
apiClient.interceptors.request.use(
  (config) => {
    console.log('[API Client] Request:', config.baseURL + config.url);
    
    // Try to get token from localStorage (context is not available in interceptor)
    const token = localStorage.getItem('authToken');
    if (token) {
      config.headers.Authorization = token;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Add response interceptor (for error handling)
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    // Do not automatically redirect on 401 here; let components handle auth state.
    if (error.response?.status === 401) {
      console.warn('[API Client] Unauthorized (401) response received');
    }
    return Promise.reject(error);
  }
);

export default apiClient;
