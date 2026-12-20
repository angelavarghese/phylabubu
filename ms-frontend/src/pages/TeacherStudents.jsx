import React, { useEffect, useState } from 'react';
import { AlertCircle, Loader, Users } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import apiClient from '../api/client';
import { useTeacherStudents } from '../hooks/useStudents';

export default function TeacherStudents() {
  const { currentUser } = useAuth();
  const [batches, setBatches] = useState([]);
  const [selectedBatchId, setSelectedBatchId] = useState('');
  const [batchesLoading, setBatchesLoading] = useState(true);
  const [batchesError, setBatchesError] = useState('');
  const { students, loading, error } = useTeacherStudents(selectedBatchId);

  useEffect(() => {
    let active = true;
    apiClient.get('/batches')
      .then(({ data }) => {
        if (!active) return;
        const allBatches = data || [];
        const visibleBatches = currentUser?.role === 'teacher'
          ? allBatches.filter(batch => String(batch.teacherId) === String(currentUser.id))
          : allBatches;
        setBatches(visibleBatches);
        if (visibleBatches.length > 0) {
          setSelectedBatchId(String(visibleBatches[0].batchId));
        }
      })
      .catch(() => {
        if (active) setBatchesError('Failed to load batches.');
      })
      .finally(() => {
        if (active) setBatchesLoading(false);
      });

    return () => {
      active = false;
    };
  }, [currentUser?.id, currentUser?.role]);

  return (
    <div className="p-6">
      <h1 className="text-2xl font-semibold mb-6 flex items-center gap-2">
        <Users className="w-6 h-6 text-indigo-600" />
        My Students
      </h1>

      <div className="bg-white rounded-lg shadow p-6 mb-6">
        <label htmlFor="student-batch" className="block text-sm font-medium text-gray-700 mb-2">
          Filter by Batch
        </label>
        <select
          id="student-batch"
          value={selectedBatchId}
          onChange={(event) => setSelectedBatchId(event.target.value)}
          disabled={batchesLoading || batches.length === 0}
          className="w-full md:w-64 px-3 py-2 border border-gray-300 rounded-lg"
        >
          <option value="">Select a batch</option>
          {batches.map(batch => (
            <option key={batch.batchId} value={batch.batchId}>
              {batch.batchNo} - {batch.branch}
            </option>
          ))}
        </select>
      </div>

      {(batchesError || error) && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg flex items-center mb-4">
          <AlertCircle className="w-5 h-5 mr-2" />
          {batchesError || error}
        </div>
      )}

      {(batchesLoading || loading) && (
        <div className="flex items-center justify-center p-6">
          <Loader className="w-6 h-6 animate-spin text-indigo-600 mr-2" />
          <span>Loading students...</span>
        </div>
      )}

      {!batchesLoading && !loading && students.length === 0 && (
        <p className="text-gray-600">
          {selectedBatchId ? 'No students found for this batch.' : 'Select a batch to view students.'}
        </p>
      )}

      {!loading && students.length > 0 && (
        <div className="bg-white rounded-lg shadow overflow-hidden">
          <table className="w-full">
            <thead className="bg-indigo-600 text-white">
              <tr>
                <th className="p-3 text-left">Name</th>
                <th className="p-3 text-left">Email</th>
                <th className="p-3 text-left">Batch ID</th>
                <th className="p-3 text-left">Student ID</th>
              </tr>
            </thead>
            <tbody>
              {students.map(student => (
                <tr key={student.studentId} className="border-b hover:bg-gray-50">
                  <td className="p-3">{student.studentName}</td>
                  <td className="p-3">{student.studentEmail}</td>
                  <td className="p-3">{student.batchId}</td>
                  <td className="p-3">{student.studentId}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="p-3 bg-gray-50 text-sm text-gray-600">
            Total: {students.length} students
          </div>
        </div>
      )}
    </div>
  );
}
