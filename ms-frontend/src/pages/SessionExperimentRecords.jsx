import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Loader, AlertCircle, BookOpen } from 'lucide-react';
import apiClient from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function SessionExperimentRecords() {
  const { sessionId } = useParams();
  const navigate = useNavigate();
  const [records, setRecords] = useState([]);
  const [session, setSession] = useState(null);
  const [experiments, setExperiments] = useState([]);
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [verifyingKeys, setVerifyingKeys] = useState([]);

  useEffect(() => {
    if (!sessionId) return;

    const fetchData = async () => {
      setLoading(true);
      setError(null);
      try {
        // Fetch session details
        const sessionRes = await apiClient.get(`/sessions/${sessionId}`);
        setSession(sessionRes.data);

        // Fetch experiment records for this session
        const recordsRes = await apiClient.get(`/experiment-records?sessionId=${sessionId}`);
        setRecords(recordsRes.data || []);

        // Fetch all experiments for name lookup
        const expsRes = await apiClient.get('/experiments_list');
        setExperiments(expsRes.data || []);

        // Fetch all students for name lookup
        const studentsRes = await apiClient.get('/students');
        setStudents(studentsRes.data || []);
      } catch (err) {
        setError(err.message || 'Failed to load experiment records');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [sessionId]);

  const { currentUser } = useAuth();

  const makeKey = (r) => `${r.sessionId}-${r.studentId}-${r.expId}`;

  const isVerifying = (r) => verifyingKeys.includes(makeKey(r));

  const verifyRecord = async (record) => {
    if (!record) return;
    const key = makeKey(record);
    setVerifyingKeys(prev => [...prev, key]);
    setError(null);
    try {
      const payload = {
        sessionId: record.sessionId,
        studentId: record.studentId,
        expId: record.expId,
        status: 'VERIFIED',
        verifiedBy: currentUser?.id,
        verifiedAt: new Date().toISOString()
      };
      await apiClient.put('/experiment-records/verify', payload);
      setRecords(prev => prev.map(r => (makeKey(r) === key ? { ...r, status: 'VERIFIED' } : r)));
    } catch (e) {
      console.error('Failed to verify record', e);
      setError('Failed to verify record');
    } finally {
      setVerifyingKeys(prev => prev.filter(k => k !== key));
    }
  };

  const getExpName = (expId) =>
    experiments.find((exp) => exp.expId === expId)?.expName || `Exp ${expId}`;

  const getStudentName = (studentId) =>
    students.find((s) => s.studentId === studentId)?.studentName || `Student ${studentId}`;

  return (
    <div className="p-6">
      <div className="flex items-center justify-between mb-6">
        <div>
          <h1 className="text-2xl font-bold flex items-center gap-2">
            <BookOpen className="w-6 h-6 text-blue-600" />
            Experiment Records
          </h1>
          {session && (
            <p className="text-sm text-gray-600 mt-2">
              Session {sessionId} | Batch {session.batchId} | Date: {new Date(session.sessionDate).toLocaleDateString()}
            </p>
          )}
        </div>
        <div className="flex gap-2">
          <button
            onClick={() => navigate(`/assign-experiments/${sessionId}`)}
            className="text-sm bg-green-600 text-white px-4 py-2 rounded hover:bg-green-700"
          >
            Assign Experiments
          </button>
          <button
            onClick={() => navigate('/sessions')}
            className="text-sm text-blue-600 hover:text-blue-700"
          >
            Back to Sessions
          </button>
        </div>
      </div>

      {loading && (
        <div className="flex items-center gap-2">
          <Loader className="w-5 h-5 animate-spin text-blue-600" />
          <span>Loading records...</span>
        </div>
      )}

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg flex items-center">
          <AlertCircle className="w-5 h-5 mr-2" />
          {error}
        </div>
      )}

      {!loading && records.length === 0 && (
        <p className="text-gray-600">No experiment records for this session.</p>
      )}

      {!loading && records.length > 0 && (
        <div className="bg-white rounded-lg shadow overflow-hidden">
          <table className="w-full">
            <thead className="bg-gray-100 border-b border-gray-300">
              <tr>
                <th className="px-4 py-3 text-left font-semibold text-gray-800">Student Name</th>
                <th className="px-4 py-3 text-left font-semibold text-gray-800">Experiment Name</th>
                <th className="px-4 py-3 text-left font-semibold text-gray-800">Experiment ID</th>
                <th className="px-4 py-3 text-left font-semibold text-gray-800">Status</th>
                <th className="px-4 py-3 text-left font-semibold text-gray-800">Actions</th>
              </tr>
            </thead>
            <tbody>
              {records.map((record) => (
                <tr
                  key={`${record.sessionId}-${record.studentId}-${record.expId}`}
                  className="border-b border-gray-200 hover:bg-gray-50"
                >
                  <td className="px-4 py-3 text-gray-800">{getStudentName(record.studentId)}</td>
                  <td className="px-4 py-3 text-gray-800">{getExpName(record.expId)}</td>
                  <td className="px-4 py-3 text-gray-600 text-sm">{record.expId}</td>
                  <td className="px-4 py-3">
                    <span
                      className={`px-2 py-1 rounded text-xs font-medium ${
                        record.status === 'VERIFIED' ? 'bg-green-100 text-green-800' :
                        record.status === 'COMPLETED' ? 'bg-blue-100 text-blue-800' :
                        record.status === 'PENDING' ? 'bg-yellow-100 text-yellow-800' :
                        'bg-gray-100 text-gray-800'
                      }`}
                    >
                      {record.status}
                    </span>
                  </td>
                  <td className="px-4 py-3">
                    {record.status === 'VERIFIED' ? (
                      <span className="px-2 py-1 rounded text-xs font-medium bg-green-50 text-green-800">Verified</span>
                    ) : record.status === 'COMPLETED' && currentUser?.role === 'teacher' ? (
                      <button
                        onClick={() => verifyRecord(record)}
                        disabled={isVerifying(record)}
                        className="px-3 py-1 bg-indigo-600 text-white rounded text-sm hover:bg-indigo-700 disabled:opacity-60"
                      >
                        {isVerifying(record) ? 'Verifying...' : 'Verify'}
                      </button>
                    ) : (
                      <span className="text-sm text-gray-500">-</span>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
