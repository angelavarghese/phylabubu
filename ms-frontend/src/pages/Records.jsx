// src/pages/Records.jsx
import React, { useState, useEffect } from "react";
import { useAuth } from "../context/useAuth";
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
  const [statusFilter, setStatusFilter] = useState('ALL');

  const fetchData = async () => {
    setLoading(true);
    setError(null);
    try {
      if (['teacher', 'staff'].includes(currentUser?.role)) {
        const [recordsRes, expsRes, studentsRes] = await Promise.all([
          apiClient.get('/experiment-records'),
          apiClient.get('/experiments_list'),
          apiClient.get('/students'),
        ]);
        setRecords(recordsRes.data || []);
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

  const visibleRecords = ['teacher', 'staff'].includes(currentUser?.role) && statusFilter !== 'ALL'
    ? records.filter(record => record.status?.toUpperCase() === statusFilter)
    : records;

  const verifyRecord = async () => {
    if (!selected || updating) return;
    const { record } = selected;
    if (record.status !== 'COMPLETED') return;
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
    } catch {
      setError('Failed to verify record');
    } finally {
      setUpdating(false);
    }
  };

  return (
    <div className="p-6">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-semibold flex items-center gap-2">
          <FileText className="w-6 h-6 text-indigo-600" />
          {['teacher', 'staff'].includes(currentUser?.role) ? 'Experiment Records' : 'My Records'}
        </h1>
        {['teacher', 'staff'].includes(currentUser?.role) && (
          <label className="flex items-center gap-2 text-sm font-medium text-gray-700">
            Status
            <select
              value={statusFilter}
              onChange={event => setStatusFilter(event.target.value)}
              className="px-3 py-2 border border-gray-300 rounded-md"
            >
              <option value="ALL">All</option>
              <option value="UNASSIGNED">Unassigned</option>
              <option value="PENDING">Pending</option>
              <option value="COMPLETED">Completed</option>
            </select>
          </label>
        )}
      </div>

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

      {!loading && visibleRecords.length === 0 ? (
        <p className="text-gray-600">{['teacher', 'staff'].includes(currentUser?.role) ? 'No experiment records found for this status.' : 'No records available.'}</p>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {!loading && visibleRecords.map((record) => {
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
                {['teacher', 'staff'].includes(currentUser?.role) && (
                  <p className="text-indigo-700 font-medium">{getStudentName(record.studentId)}</p>
                )}
                <p className="text-gray-700 mt-2">
                  <strong>Status:</strong>{' '}
                  <span className={`px-2 py-1 rounded text-xs font-medium ${record.status === 'VERIFIED' ? 'bg-green-100 text-green-800' : record.status === 'COMPLETED' ? 'bg-blue-100 text-blue-800' : record.status === 'UNASSIGNED' ? 'bg-gray-100 text-gray-800' : 'bg-yellow-100 text-yellow-800'}`}>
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
                {['teacher', 'staff'].includes(currentUser?.role) && (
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
              {['teacher', 'staff'].includes(currentUser?.role) && selected.record.status === 'COMPLETED' ? (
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
              ) : null}
              <button onClick={closeDetails} className="px-4 py-2 border rounded">Close</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
