import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { AUTH_SESSION_EXPIRED_EVENT } from '../api/client';

const AuthContext = createContext();

function getTokenExpiration(token) {
  try {
    const payload = token.split('.')[1];
    if (!payload) return null;
    const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
    const decoded = atob(base64.padEnd(Math.ceil(base64.length / 4) * 4, '='));
    const expiration = JSON.parse(decoded).exp;
    return Number.isFinite(expiration) ? expiration * 1000 : null;
  } catch {
    return null;
  }
}

export function useAuth() {
  return useContext(AuthContext);
}

export function AuthProvider({ children }) {
  const [currentUser, setCurrentUser] = useState(null);
  const [authToken, setAuthToken] = useState(null);
  const [loading, setLoading] = useState(true);

  const clearSession = useCallback(() => {
    setCurrentUser(null);
    setAuthToken(null);
    sessionStorage.removeItem('user');
    sessionStorage.removeItem('authToken');
  }, []);

  useEffect(() => {
    const handleSessionExpired = () => clearSession();
    window.addEventListener(AUTH_SESSION_EXPIRED_EVENT, handleSessionExpired);

    try {
      const token = sessionStorage.getItem('authToken');
      const storedUser = sessionStorage.getItem('user');
      const expiration = token ? getTokenExpiration(token) : null;

      if (token && storedUser && expiration && expiration > Date.now()) {
        const user = JSON.parse(storedUser);
        if (user && typeof user === 'object') {
          setAuthToken(token);
          setCurrentUser(user);
        } else {
          clearSession();
        }
      } else {
        clearSession();
      }
    } catch {
      clearSession();
    } finally {
      setLoading(false);
    }
    return () => window.removeEventListener(AUTH_SESSION_EXPIRED_EVENT, handleSessionExpired);
  }, [clearSession]);

  useEffect(() => {
    if (!authToken || !currentUser) return undefined;
    const expiration = getTokenExpiration(authToken);
    if (!expiration || expiration <= Date.now()) {
      clearSession();
      return undefined;
    }

    const timeout = window.setTimeout(clearSession, expiration - Date.now());
    return () => window.clearTimeout(timeout);
  }, [authToken, currentUser, clearSession]);

  const login = useCallback((token, user) => {
    sessionStorage.setItem('authToken', token);
    sessionStorage.setItem('user', JSON.stringify(user));
    setAuthToken(token);
    setCurrentUser(user);
  }, []);

  return (
    <AuthContext.Provider value={{ currentUser, authToken, login, logout: clearSession, loading, setCurrentUser }}>
      {children}
    </AuthContext.Provider>
  );
}
