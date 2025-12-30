// src/pages/Records.jsx
import React, { useState, useEffect } from "react";
import { useAuth } from "../context/AuthContext";
import { FileText, Loader, AlertCircle, X } from "lucide-react";
import apiClient from "../api/client";

export default function RecordsPage() {
  const { currentUser } = useAuth();
  const [records, setRecords] = useState([]);
  const [experiments, setExperiments] = useState([]);
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [selected, setSelected] = useState(null); // { record, experiment }
  const [updating, setUpdating] = useState(false);

  const fetchData = async () => {
    setLoading(true);
    setError(null);
    try {
      if (currentUser?.role === 'teacher') {
        const [recordsRes, expsRes, studentsRes] = await Promise.all([
          apiClient.get('/experiment-records'),
          apiClient.get('/experiments_list'),
          apiClient.get('/students'),
        ]);
        // Filter for records that need verification (COMPLETED)
        const allRecords = recordsRes.data || [];
        setRecords(allRecords.filter(r => r.status === 'COMPLETED'));
        setExperiments(expsRes.data || []);
        setStudents(studentsRes.data || []);
      } else {
        const [recordsRes, expsRes] = await Promise.all([
          apiClient.get(`/experiment-records?studentId=${currentUser?.id}`),
          apiClient.get('/experiments_list'),
        ]);
        setRecords(recordsRes.data || []);
        setExperiments(expsRes.data || []);
      }
    } catch (err) {
      setError(err.message || 'Failed to fetch records');
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (currentUser?.id) fetchData();
  }, [currentUser?.id]);

  const getExpById = (expId) => experiments.find((exp) => exp.expId === expId) || null;

  const getStudentName = (studentId) => {
    const s = students.find((st) => st.studentId === studentId);
    return s ? s.studentName : `Student ${studentId}`;
  };

  const openDetails = (record) => {
    const exp = getExpById(record.expId);
    setSelected({ record, exp });
  };

  const closeDetails = () => setSelected(null);

  const toggleStatus = async (newStatus) => {
    if (!selected || updating) return;
    if (selected.record.status === 'VERIFIED') {
      setError('This record has been verified by the teacher and cannot be modified.');
      return;
    }
    const { record } = selected;
    const payload = {
      sessionId: record.sessionId,
      studentId: record.studentId,
      expId: record.expId,
      status: newStatus,
    };
    try {
      setUpdating(true);
      await apiClient.put('/experiment-records', payload);
      // update local state
      setRecords(prev => prev.map(r => {
        if (r.sessionId === record.sessionId && r.studentId === record.studentId && r.expId === record.expId) {
          return { ...r, status: newStatus };
        }
        return r;
      }));
      setSelected(prev => prev ? ({ ...prev, record: { ...prev.record, status: newStatus } }) : prev);
    } catch (err) {
      console.error('Failed to update record', err);
      setError('Failed to update record');
    } finally {
      setUpdating(false);
    }
  };

  const verifyRecord = async () => {
    if (!selected || updating) return;
    const { record } = selected;
    try {
      setUpdating(true);
      const payload = {
        sessionId: record.sessionId,
        studentId: record.studentId,
        expId: record.expId,
        status: 'VERIFIED',
        verifiedBy: currentUser?.id,
        verifiedAt: new Date().toISOString()
      };
      await apiClient.put('/experiment-records/verify', payload);
      // Remove from list since it's verified
      setRecords(prev => prev.filter(r => 
        !(r.sessionId === record.sessionId && r.studentId === record.studentId && r.expId === record.expId)
      ));
      setSelected(null);
    } catch (err) {
      console.error('Failed to verify record', err);
      setError('Failed to verify record');
    } finally {
      setUpdating(false);
    }
  };

  return (
    <div className="p-6">
      <h1 className="text-2xl font-semibold mb-6 flex items-center gap-2">
        <FileText className="w-6 h-6 text-indigo-600" />
        {currentUser?.role === 'teacher' ? 'Pending Verifications' : 'My Records'}
      </h1>

      {loading && (
        <div className="flex items-center justify-center p-6">
          <Loader className="w-6 h-6 animate-spin text-indigo-600 mr-2" />
          <span>Loading records...</span>
        </div>
      )}

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg flex items-center">
          <AlertCircle className="w-5 h-5 mr-2" />
          {error}
        </div>
      )}

      {!loading && records.length === 0 ? (
        <p className="text-gray-600">{currentUser?.role === 'teacher' ? 'No pending verifications.' : 'No records available.'}</p>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {!loading && records.map((record) => {
            const exp = getExpById(record.expId);
            return (
              <div
                key={`${record.sessionId}-${record.studentId}-${record.expId}`}
                className="bg-white p-4 rounded-lg shadow border border-gray-200 hover:shadow-md cursor-pointer"
                onClick={() => openDetails(record)}
              >
                <h2 className="font-semibold text-lg">
                  {exp ? exp.expName : `Exp ${record.expId}`}
                </h2>
                {currentUser?.role === 'teacher' && (
                  <p className="text-indigo-700 font-medium">{getStudentName(record.studentId)}</p>
                )}
                <p className="text-gray-700 mt-2">
                  <strong>Status:</strong>{' '}
                  <span className={`px-2 py-1 rounded text-xs font-medium ${record.status === 'VERIFIED' ? 'bg-green-100 text-green-800' : record.status === 'COMPLETED' ? 'bg-blue-100 text-blue-800' : 'bg-yellow-100 text-yellow-800'}`}>
                    {record.status}
                  </span>
                </p>
                <p className="text-sm text-gray-500">
                  Session {record.sessionId}
                </p>
              </div>
            );
          })}
        </div>
      )}

      {/* Details modal */}
      {selected && (
        <div className="fixed inset-0 z-50 flex items-center justify-center">
          <div className="absolute inset-0 bg-black opacity-40" onClick={closeDetails} />
          <div className="bg-white rounded-lg shadow-lg max-w-2xl w-full z-10 p-6">
            <div className="flex items-start justify-between">
              <div>
                <h2 className="text-xl font-bold">{selected.exp ? selected.exp.expName : `Experiment ${selected.record.expId}`}</h2>
                {currentUser?.role === 'teacher' && (
                  <p className="text-lg text-indigo-700 font-medium">{getStudentName(selected.record.studentId)}</p>
                )}
                <p className="text-sm text-gray-600">Session {selected.record.sessionId}</p>
              </div>
              <button onClick={closeDetails} className="p-2 text-gray-600 hover:text-gray-800">
                <X className="w-5 h-5" />
              </button>
            </div>
            <div className="mt-4">
              <p className="text-gray-700">{selected.exp?.description || 'No description available.'}</p>
              {selected.exp?.videoLink && (
                <div className="mt-4">
                  <a href={selected.exp.videoLink} target="_blank" rel="noopener noreferrer" className="text-blue-600 underline">Watch Video Guide</a>
                </div>
              )}
            </div>

            <div className="mt-6 flex items-center justify-end gap-3">
              {currentUser?.role === 'teacher' ? (
                <button
                  onClick={verifyRecord}
                  disabled={updating}
                  className="px-4 py-2 bg-indigo-600 text-white rounded hover:bg-indigo-700 disabled:opacity-60"
                >
                  {updating ? 'Verifying...' : 'Verify Record'}
                </button>
              ) : selected.record.status === 'VERIFIED' ? (
                <div className="flex items-center gap-3">
                  <span className="px-3 py-1 rounded bg-green-50 text-green-800 font-medium">Verified</span>
                </div>
              ) : selected.record.status !== 'COMPLETED' ? (
                <button
                  onClick={() => toggleStatus('COMPLETED')}
                  disabled={updating}
                  className="px-4 py-2 bg-green-600 text-white rounded hover:bg-green-700 disabled:opacity-60"
                >
                  {updating ? 'Updating...' : 'Mark Completed'}
                </button>
              ) : (
                <button
                  onClick={() => toggleStatus('PENDING')}
                  disabled={updating}
                  className="px-4 py-2 bg-yellow-500 text-white rounded hover:bg-yellow-600 disabled:opacity-60"
                >
                  {updating ? 'Updating...' : 'Mark Pending'}
                </button>
              )}
              <button onClick={closeDetails} className="px-4 py-2 border rounded">Close</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
