import { useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import apiClient from '../api/client';

export default function OAuth2Callback() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { login } = useAuth();

  useEffect(() => {
    const handleCallback = async () => {
      const token = searchParams.get('token');
      const role = searchParams.get('role');
      const id = searchParams.get('id');
      const name = searchParams.get('name');
      const email = searchParams.get('email');
      const error = searchParams.get('error');
      const message = searchParams.get('message');

      if (error) {
        alert(message || 'OAuth login failed');
        navigate('/login');
        return;
      }

      if (!token || !role || !id) {
        alert('Invalid OAuth response');
        navigate('/login');
        return;
      }

      try {
        let user = {
          role,
          name,
          id: parseInt(id),
          email
        };

        // Fetch additional data for teacher (batches)
        if (role === 'teacher') {
          const batchesResp = await apiClient.get('/batches');
          const myBatches = (batchesResp.data || []).filter(b =>
            String(b.teacherId) === String(id)
          );
          user.batches = myBatches;
        }

        // Fetch additional data for student (batchId)
        if (role === 'student') {
          const studentResp = await apiClient.get(`/students/${id}`);
          user.batchId = studentResp.data.batchId;
        }

        // Set token in localStorage for API requests
        localStorage.setItem('token', `Bearer ${token}`);

        login(user);
        navigate('/dashboard');
      } catch (err) {
        console.error('OAuth callback error:', err);
        alert('Failed to complete OAuth login');
        navigate('/login');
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
