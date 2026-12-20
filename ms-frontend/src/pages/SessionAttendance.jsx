import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Loader, Mail } from 'lucide-react';
import { useAttendanceSession } from '../hooks/useAttendance';
import apiClient from '../api/client';

export default function SessionAttendance() {
  const { sessionId } = useParams();
  const navigate = useNavigate();
  const { records, loading, error, fetchSessionRecords, updateAttendanceRecord, deleteAttendanceRecords } = useAttendanceSession();
  const [localMarks, setLocalMarks] = useState({});
  const [assignedExperiments, setAssignedExperiments] = useState({});
  const [experimentsError, setExperimentsError] = useState('');

  useEffect(() => {
    if (!sessionId) return;
    fetchSessionRecords(sessionId).then((data) => {
      const marks = {};
      (data || []).forEach(r => { marks[r.studentId] = r.status; });
      setLocalMarks(marks);
    }).catch(() => console.error('Failed to load attendance records.'));

    Promise.all([
      apiClient.get('/experiment-records', { params: { sessionId } }),
      apiClient.get('/experiments_list')
    ])
      .then(([recordsResponse, experimentsResponse]) => {
        const grouped = {};
        const experimentNames = new Map((experimentsResponse.data || []).map(exp => [exp.expId, exp.expName]));
        (recordsResponse.data || []).forEach(rec => {
          if (!grouped[rec.studentId]) {
            grouped[rec.studentId] = { names: [], ids: [] };
          }
          grouped[rec.studentId].names.push(experimentNames.get(rec.expId) || `Experiment ${rec.expId}`);
          grouped[rec.studentId].ids.push(rec.expId);
        });
        setAssignedExperiments(grouped);
      })
      .catch(() => setExperimentsError('Failed to load assigned experiments.'));
  }, [sessionId]);

  const toggleMark = async (studentId) => {
    const current = localMarks[studentId] || 'PRESENT';
    const next = current === 'PRESENT' ? 'ABSENT' : 'PRESENT';
    try {
      await updateAttendanceRecord({ sessionId: parseInt(sessionId), studentId: parseInt(studentId), status: next });
      setLocalMarks(prev => ({ ...prev, [studentId]: next }));
    } catch {
      alert('Failed to update attendance');
    }
  };

  const handleSendReminders = async () => {
    if (!confirm('Send email reminders to all students in this session?')) return;
    try {
      await apiClient.post(`/sessions/${sessionId}/notify`);
      alert('Reminders sent successfully');
    } catch {
      alert('Failed to send reminders');
    }
  };

  return (
    <div className="p-6">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold">Session Attendance</h1>
        <div className="flex gap-3">
          <button
            onClick={handleSendReminders}
            className="flex items-center gap-2 px-3 py-2 bg-indigo-600 text-white rounded hover:bg-indigo-700 text-sm"
          >
            <Mail className="w-4 h-4" />
            Send Reminders
          </button>
          <button onClick={() => navigate('/sessions')} className="text-sm text-indigo-600">Back to Sessions</button>
        </div>
      </div>

      {loading && (
        <div className="flex items-center gap-2">
          <Loader className="w-5 h-5 animate-spin text-indigo-600" />
          <span>Loading attendance...</span>
        </div>
      )}

      {error && (
        <div className="text-red-600">{error}</div>
      )}
      {experimentsError && (
        <div className="text-red-600">{experimentsError}</div>
      )}

      {!loading && (!records || records.length === 0) && (
        <div className="text-gray-600">No attendance records for this session.</div>
      )}

      {!loading && records && records.length > 0 && (
        <div className="grid grid-cols-1 gap-4">
          {records.map(r => (
            <div key={`${r.sessionId}-${r.studentId}`} className="bg-white p-4 rounded shadow flex items-center justify-between">
              <div>
                <div className="font-semibold">{r.studentName || r.studentId}</div>
                <div className="text-sm text-gray-500">ID: {r.studentId}</div>
                {assignedExperiments[r.studentId] && (
                  <div className="text-xs text-gray-600 mt-1">
                    <div>Exps: {assignedExperiments[r.studentId].names.join(', ')}</div>
                    <div>IDs: {assignedExperiments[r.studentId].ids.join(', ')}</div>
                  </div>
                )}
              </div>
              <div className="flex items-center gap-3">
                <button onClick={() => toggleMark(r.studentId)} className={`px-3 py-1 rounded ${ (localMarks[r.studentId] || r.status) === 'PRESENT' ? 'bg-green-100 text-green-700' : 'bg-gray-100 text-gray-700'}`}>
                  {(localMarks[r.studentId] || r.status) === 'PRESENT' ? 'Present' : 'Absent'}
                </button>
                  <button
                    onClick={async () => {
                      if (!confirm('Delete this attendance record?')) return;
                      try {
                        await deleteAttendanceRecords([{ sessionId: parseInt(sessionId), studentId: r.studentId }]);
                      } catch {
                        alert('Failed to delete attendance record');
                      }
                    }}
                    className="px-3 py-1 rounded bg-red-100 text-red-700"
                  >
                    Delete
                  </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
