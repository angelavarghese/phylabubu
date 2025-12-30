import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Loader, AlertCircle, CheckCircle } from 'lucide-react';
import apiClient from '../api/client';

export default function AssignExperiments() {
  const { sessionId } = useParams();
  const navigate = useNavigate();
  const [session, setSession] = useState(null);
  const [students, setStudents] = useState([]);
  const [experiments, setExperiments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [success, setSuccess] = useState(false);

  // Track selected experiments per student: { studentId: [expId1, expId2, ...] }
  const [assignments, setAssignments] = useState({});

  useEffect(() => {
    const fetchData = async () => {
      setLoading(true);
      setError(null);
      try {
        // Get session details
        const sessionRes = await apiClient.get(`/sessions/${sessionId}`);
        setSession(sessionRes.data);

        // Get students in this batch
        const studentsRes = await apiClient.get(`/students`);
        const allStudents = studentsRes.data || [];
        const batchStudents = allStudents.filter(s => s.batchId === sessionRes.data.batchId);
        setStudents(batchStudents);

        // Get all experiments
        const expsRes = await apiClient.get('/experiments_list');
        setExperiments(expsRes.data || []);

        // Initialize assignments object
        const initAssignments = {};
        batchStudents.forEach(s => {
          initAssignments[s.studentId] = [];
        });
        setAssignments(initAssignments);
      } catch (err) {
        setError(err.message || 'Failed to load data');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    if (sessionId) {
      fetchData();
    }
  }, [sessionId]);

  const toggleExperiment = (studentId, expId) => {
    setAssignments(prev => {
      const studentExps = prev[studentId] || [];
      if (studentExps.includes(expId)) {
        return {
          ...prev,
          [studentId]: studentExps.filter(e => e !== expId)
        };
      } else {
        return {
          ...prev,
          [studentId]: [...studentExps, expId]
        };
      }
    });
  };

  const handleSubmit = async () => {
    try {
      setSubmitting(true);
      setError(null);

      // Create experiment records for all selected assignments
      const records = [];
      Object.entries(assignments).forEach(([studentId, expIds]) => {
        expIds.forEach(expId => {
          records.push({
            sessionId: parseInt(sessionId),
            studentId: parseInt(studentId),
            expId: parseInt(expId),
            status: 'PENDING'
          });
        });
      });

      if (records.length === 0) {
        setError('Please assign at least one experiment to a student');
        setSubmitting(false);
        return;
      }

      // Create records via bulk endpoint
      await apiClient.post('/experiment-records/bulk', records);
      setSuccess(true);
      setTimeout(() => {
        navigate(`/session-experiment-records/${sessionId}`);
      }, 1500);
    } catch (err) {
      setError(err.message || 'Failed to assign experiments');
      console.error(err);
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="p-6 flex items-center justify-center">
        <Loader className="w-6 h-6 animate-spin text-blue-600 mr-2" />
        <span>Loading...</span>
      </div>
    );
  }

  return (
    <div className="p-6">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold">Assign Experiments</h1>
        <button
          onClick={() => navigate(`/session-experiment-records/${sessionId}`)}
          className="text-sm text-gray-600 hover:text-gray-700"
        >
          Back
        </button>
      </div>

      {session && (
        <div className="mb-6 p-4 bg-blue-50 rounded-lg">
          <p className="text-sm text-gray-700">
            <strong>Session ID:</strong> {sessionId} | <strong>Batch:</strong> {session.batchId} | 
            <strong> Date:</strong> {new Date(session.sessionDate).toLocaleDateString()}
          </p>
        </div>
      )}

      {error && (
        <div className="mb-6 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg flex items-center">
          <AlertCircle className="w-5 h-5 mr-2" />
          {error}
        </div>
      )}

      {success && (
        <div className="mb-6 bg-green-50 border border-green-200 text-green-700 px-4 py-3 rounded-lg flex items-center">
          <CheckCircle className="w-5 h-5 mr-2" />
          Experiments assigned successfully! Redirecting...
        </div>
      )}

      {students.length === 0 ? (
        <p className="text-gray-600">No students in this batch.</p>
      ) : (
        <div className="space-y-6">
          {students.map(student => (
            <div key={student.studentId} className="bg-white border rounded-lg p-6 shadow">
              <h3 className="text-lg font-semibold text-gray-800 mb-4">
                {student.studentName} (ID: {student.studentId})
              </h3>

              {experiments.length === 0 ? (
                <p className="text-gray-500">No experiments available</p>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                  {experiments.map(exp => (
                    <label key={exp.expId} className="flex items-start gap-3 p-3 border rounded hover:bg-gray-50 cursor-pointer">
                      <input
                        type="checkbox"
                        checked={(assignments[student.studentId] || []).includes(exp.expId)}
                        onChange={() => toggleExperiment(student.studentId, exp.expId)}
                        className="mt-1"
                      />
                      <div>
                        <p className="font-medium text-gray-800">{exp.expName}</p>
                        <p className="text-sm text-gray-600">{exp.description}</p>
                      </div>
                    </label>
                  ))}
                </div>
              )}

              <div className="mt-3 text-sm text-gray-500">
                Selected: {(assignments[student.studentId] || []).length} experiment(s)
              </div>
            </div>
          ))}
        </div>
      )}

      <div className="mt-8 flex gap-3 justify-end">
        <button
          onClick={() => navigate(`/session-experiment-records/${sessionId}`)}
          className="px-4 py-2 border border-gray-300 rounded-lg hover:bg-gray-50"
        >
          Cancel
        </button>
        <button
          onClick={handleSubmit}
          disabled={submitting}
          className="px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 disabled:bg-gray-400"
        >
          {submitting ? 'Assigning...' : 'Assign Experiments'}
        </button>
      </div>
    </div>
  );
}
