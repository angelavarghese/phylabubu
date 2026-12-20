import axios from 'axios';

export const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || '/api').replace(/\/+$/, '');
const API_ORIGIN = new URL(API_BASE_URL, window.location.origin).origin;
export const GOOGLE_OAUTH_URL = `${API_ORIGIN}/oauth2/authorization/google`;
export const AUTH_SESSION_EXPIRED_EVENT = 'app:auth-session-expired';
export const FORBIDDEN_RESPONSE_EVENT = 'app:forbidden-response';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add request interceptor to include auth token
apiClient.interceptors.request.use(
  (config) => {
    const token = sessionStorage.getItem('authToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Add response interceptor (for error handling)
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const code = error.response?.data?.code;

    if (status === 401) {
      sessionStorage.removeItem('authToken');
      sessionStorage.removeItem('user');
      window.dispatchEvent(new Event(AUTH_SESSION_EXPIRED_EVENT));
      if (window.location.pathname !== '/login') {
        window.location.replace('/login');
      }
    } else if (status === 403 && code !== 'PASSWORD_NOT_SET') {
      window.dispatchEvent(new Event(FORBIDDEN_RESPONSE_EVENT));
    }
    return Promise.reject(error);
  }
);

export default apiClient;
