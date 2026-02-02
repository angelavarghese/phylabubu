// src/pages/Login.jsx
import React, { useState } from 'react';
import { BookOpen } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import apiClient from '../api/client';
import { useNavigate, useLocation } from 'react-router-dom';
import SetPasswordPage from './SetPassword';

export default function LoginPage({ setCurrentView }) {
  const [role, setRole] = useState('student');
  const [credentials, setCredentials] = useState({ username: '', password: '' });
  const [showSetPassword, setShowSetPassword] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const from = location.state?.from?.pathname || '/';

  // Display OAuth error messages passed via query params
  React.useEffect(() => {
    if (location.search) {
      const params = new URLSearchParams(location.search);
      const error = params.get('error');
      const message = params.get('message');
      if (error) {
        setErrorMessage(message || 'Access denied. Please sign in with your organization account.');
      }
    }
  }, [location.search]);

  const handleLogin = async (e) => {
    e.preventDefault();
    const username = (credentials.username || '').trim();
    const password = (credentials.password || '').trim();
    setErrorMessage('');
    if (!username || !password) {
      setErrorMessage('Enter username and password');
      return;
    }

    try {
      const resp = await apiClient.post('/auth/login', {
        username,
        password,
        role
      });

      const data = resp.data;
      let user = {
        role: data.role,
        name: data.name,
        id: data.id,
        email: data.email
      };

      // Fetch additional data for teacher (batches)
      if (role === 'teacher') {
        const batchesResp = await apiClient.get('/batches');
        const myBatches = (batchesResp.data || []).filter(b =>
          String(b.teacherId) === String(data.id)
        );
        user.batches = myBatches;
      }

      // Fetch additional data for student (batchId)
      if (role === 'student') {
        const studentResp = await apiClient.get(`/students/${data.id}`);
        user.batchId = studentResp.data.batchId;
      }

      console.log('User logged in:', user);
      login(user);
      setCurrentView('dashboard');
      navigate(from, { replace: true });
    } catch (err) {
      console.error('Login error:', err);
      
      // Check if password is not set
      if (err.response?.status === 403 && err.response?.data?.code === 'PASSWORD_NOT_SET') {
        setErrorMessage(err.response?.data?.message || 'Password not set. Please set your password.');
        setShowSetPassword(true);
        return;
      }
      setErrorMessage(err.response?.data?.message || 'Invalid credentials');
    }
  };

  const handlePasswordSet = () => {
    setShowSetPassword(false);
    setCredentials({ username: '', password: '' });
    alert('Password set successfully! Please login with your new password.');
  };

  if (showSetPassword) {
    return (
      <SetPasswordPage 
        username={credentials.username} 
        role={role} 
        onPasswordSet={handlePasswordSet}
      />
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex items-center justify-center p-4">
      <div className="bg-white rounded-lg shadow-xl p-8 w-full max-w-md">
        <div className="text-center mb-8">
          <img src="/rvce-logo.jpeg" alt="RVCE Logo" className="h-16 mx-auto mb-4 bg-white rounded p-1" />
          <h1 className="text-2xl font-bold text-gray-800">Physics Laboratory</h1>
          <h2 className="text-xl font-semibold text-indigo-600 mb-2">Management System</h2>
          <p className="text-gray-600 mt-2">Sign in to your account</p>
        </div>

        {errorMessage && (
          <div className="mb-4 p-3 rounded border border-red-300 bg-red-50 text-red-700 text-sm">
            <p>{errorMessage}</p>
            <div className="mt-2 flex gap-2">
              <button
                type="button"
                onClick={() => setShowSetPassword(true)}
                className="px-3 py-1 bg-indigo-600 text-white rounded hover:bg-indigo-700"
              >
                {errorMessage.includes('Password not set') ? 'Set password now' : 'Reset password'}
              </button>
            </div>
          </div>
        )}

        <form onSubmit={handleLogin}>
          <div className="mb-4">
            <label className="block text-gray-700 mb-2">Role</label>
            <select
              value={role}
              onChange={(e) => setRole(e.target.value)}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
            >
              <option value="student">Student</option>
              <option value="teacher">Teacher</option>
              <option value="staff">Staff</option>
            </select>
          </div>

          <div className="mb-4">
            <label className="block text-gray-700 mb-2">Username</label>
            <input
              type="text"
              value={credentials.username}
              onChange={(e) => setCredentials({...credentials, username: e.target.value})}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
              placeholder="Enter username"
            />
          </div>

          <div className="mb-6">
            <label className="block text-gray-700 mb-2">Password</label>
            <input
              type="password"
              value={credentials.password}
              onChange={(e) => setCredentials({...credentials, password: e.target.value})}
              className="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
              placeholder="Enter password"
            />
          </div>

          <button
            type="submit"
            className="w-full bg-indigo-600 text-white py-2 rounded-lg hover:bg-indigo-700 transition duration-200"
          >
            Sign In
          </button>

          <div className="mt-3 text-center">
            <button
              type="button"
              onClick={() => setShowSetPassword(true)}
              className="text-sm text-indigo-600 hover:text-indigo-800 underline"
            >
              Set or reset your password
            </button>
          </div>

          <div className="mt-4">
            <div className="relative">
              <div className="absolute inset-0 flex items-center">
                <div className="w-full border-t border-gray-300"></div>
              </div>
              <div className="relative flex justify-center text-sm">
                <span className="px-2 bg-white text-gray-500">Or continue with</span>
              </div>
            </div>

            <a
              href="http://localhost:8080/oauth2/authorization/google"
              className="mt-4 w-full flex items-center justify-center gap-2 bg-white border border-gray-300 text-gray-700 py-2 rounded-lg hover:bg-gray-50 transition duration-200"
            >
              <svg className="w-5 h-5" viewBox="0 0 24 24">
                <path fill="#4285F4" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
                <path fill="#34A853" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
                <path fill="#FBBC05" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"/>
                <path fill="#EA4335" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
              </svg>
              Sign in with Google
            </a>
          </div>
        </form>
      </div>
    </div>
  );
}
