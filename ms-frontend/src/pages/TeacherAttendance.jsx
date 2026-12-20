// src/pages/TeacherAttendance.jsx
import React, { useState, useEffect } from 'react';
import { Calendar, Loader } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useAttendanceSession } from '../hooks/useAttendance';
import { useNavigate } from 'react-router-dom';
import apiClient from '../api/client';

export default function TeacherAttendance() {
  const { currentUser } = useAuth();
  const [batchId, setBatchId] = useState(null);
  const [teacherBatches, setTeacherBatches] = useState([]);
  const [batchesError, setBatchesError] = useState('');
  const [sessionDate, setSessionDate] = useState(new Date().toISOString().split('T')[0]);
  const navigate = useNavigate();

  const { startSession, loading, error } = useAttendanceSession();

  useEffect(() => {
    let active = true;
    apiClient.get('/batches')
      .then(({ data }) => {
        if (!active) return;
        const batches = data || [];
        setTeacherBatches(currentUser?.role === 'teacher'
          ? batches.filter(batch => String(batch.teacherId) === String(currentUser.id))
          : batches);
      })
      .catch(() => {
        if (active) setBatchesError('Failed to load batches.');
      });

    return () => {
      active = false;
    };
  }, [currentUser?.id, currentUser?.role]);

  useEffect(() => {
    if (!batchId && Array.isArray(teacherBatches) && teacherBatches.length > 0) {
      setBatchId(String(teacherBatches[0].batchId));
    }
  }, [teacherBatches]);

  const handleStartSession = async (e) => {
    e.preventDefault();
    if (!batchId || !sessionDate) {
      alert('Please select batch and date');
      return;
    }
    try {
      const newSession = await startSession({
        batchId: parseInt(batchId),
        sessionDate: sessionDate,
      });
      const id = newSession.sessionId;
      if (id) {
        navigate(`/session-attendance/${id}`);
      } else {
        alert('Session created but no ID returned');
      }
    } catch (err) {
      alert('Failed to start session');
    }
  };

  return (
    <div className="p-6">
      <h1 className="text-2xl font-semibold mb-6 flex items-center gap-2">
        <Calendar className="w-6 h-6 text-indigo-600" />
        Start New Session
      </h1>
      {batchesError && <p role="alert" className="mb-4 text-red-600">{batchesError}</p>}
      {error && <p role="alert" className="mb-4 text-red-600">{error}</p>}

      <div className="bg-white rounded-lg shadow p-6 mb-6">
        <h2 className="text-lg font-bold mb-4">Start New Session</h2>
        <form onSubmit={handleStartSession} className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">Batch</label>
              {Array.isArray(teacherBatches) && teacherBatches.length > 0 ? (
                <select value={batchId || ''} onChange={(e) => setBatchId(e.target.value)} className="w-full px-3 py-2 border border-gray-300 rounded-lg">
                  <option value="">Select Batch</option>
                  {teacherBatches.map(b => (
                    <option key={b.batchId} value={b.batchId}>{b.batchNo} — {b.branch} (ID: {b.batchId})</option>
                  ))}
                </select>
              ) : (
                <input type="number" required value={batchId || ''} onChange={(e) => setBatchId(e.target.value)} className="w-full px-3 py-2 border border-gray-300 rounded-lg" placeholder="Enter batch ID" />
              )}
            </div>
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">Session Date</label>
              <input type="date" required value={sessionDate} onChange={(e) => setSessionDate(e.target.value)} className="w-full px-3 py-2 border border-gray-300 rounded-lg" />
            </div>
          </div>
          <button type="submit" disabled={loading} className="w-full bg-indigo-600 text-white py-2 rounded-lg hover:bg-indigo-700 disabled:opacity-50 flex items-center justify-center gap-2">
            {loading && <Loader className="w-4 h-4 animate-spin" />} Start Session
          </button>
        </form>
      </div>
    </div>
  );
}
