// src/pages/Students.jsx
import React, { useState, useEffect } from 'react';
import { Loader, AlertCircle } from 'lucide-react';
import apiClient from '../api/client';

export default function StudentsList(){
  const [students, setStudents] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchStudents = async () => {
      setLoading(true);
      setError(null);
      try {
        const response = await apiClient.get('/students');
        setStudents(response.data);
      } catch (err) {
        setError(err.message || 'Failed to fetch students');
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchStudents();
  }, []);

  return (
    <div className="p-6">
      <div className="bg-white rounded-lg shadow">
        <div className="p-6 border-b flex items-center justify-between">
          <h2 className="text-2xl font-bold">Students</h2>
          <button className="bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700">
            Add Student
          </button>
        </div>
        {loading && (
          <div className="flex items-center justify-center p-6">
            <Loader className="w-6 h-6 animate-spin text-indigo-600 mr-2" />
            <span>Loading students...</span>
          </div>
        )}
        {error && (
          <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg m-6 flex items-center">
            <AlertCircle className="w-5 h-5 mr-2" />
            {error}
          </div>
        )}
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead className="bg-gray-50">
              <tr>
                <th className="text-left p-4">USN</th>
                <th className="text-left p-4">Name</th>
                <th className="text-left p-4">Email</th>
                <th className="text-left p-4">Batch</th>
                <th className="text-left p-4">Actions</th>
              </tr>
            </thead>
            <tbody>
              {!loading && students.map(student => (
                <tr key={student.studentId} className="border-b hover:bg-gray-50">
                  <td className="p-4">{student.usn || 'N/A'}</td>
                  <td className="p-4">{student.studentName}</td>
                  <td className="p-4">{student.studentEmail}</td>
                  <td className="p-4">{student.batchId || 'N/A'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
