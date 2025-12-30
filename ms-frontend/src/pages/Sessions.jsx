// src/pages/Sessions.jsx
import React, { useState, useEffect } from "react";
import { Calendar, Loader, AlertCircle } from "lucide-react";
import apiClient from "../api/client";
import { useNavigate } from "react-router-dom";
import { useAuth } from '../context/AuthContext';

export default function TeacherSessions() {
  const navigate = useNavigate();
  const [sessions, setSessions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [startBatch, setStartBatch] = useState('');
  const [filterBatch, setFilterBatch] = useState('');
  const [startDate, setStartDate] = useState(new Date().toISOString().split('T')[0]);
  const [batches, setBatches] = useState([]);
  const { currentUser } = useAuth();
  const [batchesError, setBatchesError] = useState(null);

  useEffect(() => {
    const fetchSessions = async () => {
      setLoading(true);
      setError(null);
      try {
        const response = await apiClient.get("/sessions");
        setSessions(response.data || []);
      } catch (err) {
        setError(err.message || "Failed to fetch sessions");
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchSessions();
    // fetch batches to allow starting sessions
    const fetchBatches = async () => {
      try {
        const resp = await apiClient.get('/batches');
        const all = resp.data || [];
        if (currentUser?.role === 'teacher') {
          setBatches(all.filter(b => String(b.teacherId) === String(currentUser.id)));
        } else {
          setBatches(all);
        }
      } catch (e) {
        console.warn('Failed to load batches', e);
        // If unauthorized, show friendly message in UI by storing error state
        setBatches([]);
        setError('Failed to load batches');
      }
    };

    // If currentUser already has batches from login, use them immediately as a fallback
    if (currentUser?.batches && currentUser.batches.length > 0) {
      setBatches(currentUser.batches);
    }
    fetchBatches();
  }, []);

  const retryFetchBatches = async () => {
    setBatchesError(null);
    try {
      const resp = await apiClient.get('/batches');
      const all = resp.data || [];
      if (currentUser?.role === 'teacher') {
        setBatches(all.filter(b => String(b.teacherId) === String(currentUser.id)));
      } else {
        setBatches(all);
      }
    } catch (e) {
      console.warn('Retry failed to load batches', e);
      setBatchesError('Failed to load batches (retry)');
    }
  };

  const handleStartClick = async () => {
    if (!startBatch) return alert('Please enter Batch ID');
    try {
      setLoading(true);
      const payload = { batchId: parseInt(startBatch), sessionDate: startDate };
      const resp = await apiClient.post('/sessions', payload);
      const newSession = resp.data;
      if (newSession && (newSession.sessionId || newSession.id)) {
        const id = newSession.sessionId || newSession.id;
        navigate(`/session-attendance/${id}`);
      } else {
        alert('Session created but no ID returned');
      }
    } catch (err) {
      console.error('Failed to start session', err);
      alert('Failed to start session');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="p-6">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-800">Upcoming Sessions</h1>
        <div className="flex items-center gap-3">
          {currentUser?.role === 'teacher' ? (
            <select className="px-3 py-2 border rounded" value={startBatch} onChange={(e)=> setStartBatch(e.target.value)}>
              <option value="">Select Batch</option>
              {batches.map(b => (
                <option key={b.batchId} value={b.batchId}>{b.batchNo} - {b.branch} (ID: {b.batchId})</option>
              ))}
            </select>
          ) : (
            <input type="number" id="start-batch" placeholder="Batch ID" className="px-3 py-2 border rounded" onChange={(e)=> setStartBatch(e.target.value)} />
          )}
          <input type="date" id="start-date" value={startDate} onChange={(e)=> setStartDate(e.target.value)} className="px-3 py-2 border rounded" />
          <button onClick={handleStartClick} className="bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700">Start New Session</button>
        </div>
      </div>

      {/* Filter by Batch */}
      <div className="mb-6">
        <label className="block text-sm font-medium text-gray-700 mb-2">Filter by Batch</label>
        <select value={filterBatch} onChange={(e) => setFilterBatch(e.target.value)} className="px-3 py-2 border rounded">
          <option value="">All Batches</option>
          {batches.map(b => (
            <option key={b.batchId} value={b.batchId}>{b.batchNo} - {b.branch} (ID: {b.batchId})</option>
          ))}
        </select>
      </div>

      {loading && (
        <div className="flex items-center justify-center p-6">
          <Loader className="w-6 h-6 animate-spin text-indigo-600 mr-2" />
          <span>Loading sessions...</span>
        </div>
      )}

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg flex items-center">
          <AlertCircle className="w-5 h-5 mr-2" />
          {error}
        </div>
      )}

      {/* Batches error / retry UI */}
      {batchesError && (
        <div className="mt-4">
          <div className="text-sm text-red-600 mb-2">{batchesError}</div>
          <button onClick={retryFetchBatches} className="px-3 py-1 bg-indigo-600 text-white rounded">Retry loading batches</button>
        </div>
      )}

      {!loading && sessions.length === 0 && (
        <p className="text-gray-600">No sessions found. Create one to get started.</p>
      )}

      {!loading && sessions.length > 0 && (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
          {sessions
            .filter(session => !filterBatch || String(session.batchId) === String(filterBatch))
            .map((session) => (
            <div
              key={session.sessionId || session.id}
              className="bg-white p-6 rounded-lg shadow hover:shadow-lg transition"
            >
              <h2 className="text-xl font-semibold text-indigo-700 mb-2">
                Batch {session.batchId}
              </h2>

              <div className="flex items-center text-gray-600 mb-2">
                <Calendar className="w-5 h-5 mr-2" />
                {new Date(session.sessionDate).toLocaleDateString()}
              </div>

              <div className="text-sm text-gray-500 mb-4">
                Session ID: {session.sessionId}
              </div>

              <button
                onClick={() => {
                  const id = session.sessionId || session.id;
                  if (id) navigate(`/session-attendance/${id}`);
                  else alert('No session id available');
                }}
                className="mt-3 w-full bg-indigo-600 text-white py-2 rounded-lg hover:bg-indigo-700 transition"
              >
                View Details
              </button>
              {currentUser?.role === 'teacher' && (
                <button
                  onClick={() => {
                    const id = session.sessionId || session.id;
                    if (id) navigate(`/session-experiment-records/${id}`);
                    else alert('No session id available');
                  }}
                  className="mt-2 w-full bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 transition"
                >
                  View Experiment Records
                </button>
              )}
              {currentUser?.role === 'teacher' && (
                <button
                  onClick={async () => {
                    const id = session.sessionId || session.id;
                    if (!id) return alert('No session id available');
                    if (!confirm('Delete this session and its attendance records?')) return;
                    try {
                      await apiClient.delete(`/sessions/${id}`);
                      setSessions(prev => prev.filter(s => (s.sessionId || s.id) !== id));
                    } catch (e) {
                      console.error('Failed to delete session', e);
                      alert('Failed to delete session');
                    }
                  }}
                  className="mt-2 w-full bg-red-600 text-white py-2 rounded-lg hover:bg-red-700 transition"
                >
                  Delete Session
                </button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

