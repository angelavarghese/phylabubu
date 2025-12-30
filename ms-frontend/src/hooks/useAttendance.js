import { useState, useEffect } from 'react';
import apiClient from '../api/client';

/**
 * Hook to manage attendance sessions and marking
 */
export const useAttendanceSession = () => {
  const [session, setSession] = useState(null);
  const [records, setRecords] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  /**
   * Start a new attendance session
   */
  const startSession = async (sessionData) => {
    setLoading(true);
    setError(null);
    try {
      const response = await apiClient.post('/sessions', sessionData);
      setSession(response.data);
      return response.data;
    } catch (err) {
      setError(err.message || 'Failed to start session');
      throw err;
    } finally {
      setLoading(false);
    }
  };

  /**
   * Fetch attendance records for a specific session
   */
  const fetchSessionRecords = async (sessionId) => {
    setLoading(true);
    setError(null);
    try {
      const response = await apiClient.get(`/sessions/${sessionId}/records`);
      setRecords(response.data);
      return response.data;
    } catch (err) {
      setError(err.message || 'Failed to fetch session records');
      throw err;
    } finally {
      setLoading(false);
    }
  };

  /**
   * Update attendance marks for multiple records
   */
  const updateAttendanceMarks = async (recordsData) => {
    setLoading(true);
    setError(null);
    try {
      const response = await apiClient.put('/attendance-records', recordsData);
      setRecords(response.data);
      return response.data;
    } catch (err) {
      setError(err.message || 'Failed to update attendance marks');
      throw err;
    } finally {
      setLoading(false);
    }
  };

  /**
   * Update a single attendance record (sessionId, studentId, status)
   */
  const updateAttendanceRecord = async ({ sessionId, studentId, status }) => {
    setLoading(true);
    setError(null);
    try {
      // backend accepts bulk updates; send a single-element array
      const payload = [{ sessionId, studentId, status }];
      const response = await apiClient.put('/attendance-records', payload);
      // update local records if response returns updated list or record
      if (Array.isArray(response.data)) {
        setRecords(prev => {
          const updated = [...prev];
          response.data.forEach((r) => {
            const idx = updated.findIndex(rr => rr.studentId === r.studentId && rr.sessionId === r.sessionId);
            if (idx >= 0) updated[idx] = r;
            else updated.push(r);
          });
          return updated;
        });
      }
      return response.data;
    } catch (err) {
      setError(err.message || 'Failed to update attendance record');
      throw err;
    } finally {
      setLoading(false);
    }
  };

  /**
   * Delete specific attendance records (accepts array of {sessionId, studentId})
   */
  const deleteAttendanceRecords = async (recordDtos) => {
    setLoading(true);
    setError(null);
    try {
      await apiClient.delete('/attendance-records', { data: recordDtos });
      // Remove deleted records from local state
      setRecords(prev => prev.filter(r => !recordDtos.some(d => d.sessionId === r.sessionId && d.studentId === r.studentId)));
    } catch (err) {
      setError(err.message || 'Failed to delete attendance records');
      throw err;
    } finally {
      setLoading(false);
    }
  };

  return {
    session,
    records,
    loading,
    error,
    startSession,
    fetchSessionRecords,
    updateAttendanceMarks,
    updateAttendanceRecord,
    deleteAttendanceRecords,
  };
};

/**
 * Hook to fetch all sessions (for teachers)
 */
export const useAttendanceSessions = () => {
  const [sessions, setSessions] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const fetchSessions = async (batchId) => {
    setLoading(true);
    setError(null);
    try {
      const response = await apiClient.get('/sessions', {
        params: { batchId },
      });
      setSessions(response.data);
      return response.data;
    } catch (err) {
      setError(err.message || 'Failed to fetch sessions');
      throw err;
    } finally {
      setLoading(false);
    }
  };

  return { sessions, loading, error, fetchSessions };
};
