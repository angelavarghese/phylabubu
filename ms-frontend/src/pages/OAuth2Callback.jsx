import { useEffect, useRef } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import apiClient from '../api/client';

export default function OAuth2Callback() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { login } = useAuth();
  const callbackStarted = useRef(false);

  useEffect(() => {
    if (callbackStarted.current) return;
    callbackStarted.current = true;

    const handleCallback = async () => {
      const code = searchParams.get('code');
      const error = searchParams.get('error');
      window.history.replaceState(window.history.state, '', window.location.pathname);

      if (error) {
        alert('Google sign-in failed. Please try again.');
        navigate('/login', { replace: true });
        return;
      }

      if (!code) {
        alert('Google sign-in failed. Please try again.');
        navigate('/login', { replace: true });
        return;
      }

      try {
        const exchangeResp = await apiClient.post('/auth/oauth2/exchange', { code });
        const { token, role, id, name, email } = exchangeResp.data;

        if (!token || !role || !id) {
          alert('Google sign-in failed. Please try again.');
          navigate('/login', { replace: true });
          return;
        }

        const user = {
          role,
          name,
          id,
          email
        };
        login(token, user);
        navigate('/', { replace: true });
      } catch {
        alert('Google sign-in failed. Please try again.');
        navigate('/login', { replace: true });
      }
    };

    handleCallback();
  }, [searchParams, navigate, login]);

  return (
    <div className="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex items-center justify-center">
      <div className="text-center">
        <div className="animate-spin rounded-full h-16 w-16 border-b-2 border-indigo-600 mx-auto"></div>
        <p className="mt-4 text-gray-600">Completing login...</p>
      </div>
    </div>
  );
}
