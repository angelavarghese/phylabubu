// src/pages/TeacherStudents.jsx
import React, { useState, useEffect } from 'react';
import { Users, Loader, AlertCircle } from 'lucide-react';
import axios from 'axios';

export default function TeacherStudents() {
  const [teachers, setTeachers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchTeachers = async () => {
      try {
        const response = await axios.get('/api/teachers');
        setTeachers(response.data);
      } catch (err) {
        setError(err);
      } finally {
        setLoading(false);
      }
    };

    fetchTeachers();
  }, []);

  return (
    <div className="p-6">
      <h1 className="text-2xl font-semibold mb-6 flex items-center gap-2">
        <Users className="w-6 h-6 text-indigo-600" />
        My Students
      </h1>

      {/* New Section for Teachers */}
      <h2 className="text-xl font-semibold mb-4">Teachers</h2>
      {loading ? (
        <Loader className="w-6 h-6" />
      ) : error ? (
        <AlertCircle className="w-6 h-6 text-red-600" />
      ) : (
        <ul className="list-disc pl-5">
          {teachers.map((teacher) => (
            <li key={teacher.id} className="mb-2">
              {teacher.name} - {teacher.dept}
            </li>
          ))}
        </ul>
      )}

      {/* Filter by Batch */}
      <div className="bg-white rounded-lg shadow p-6 mb-6">
        <label className="block text-sm font-medium text-gray-700 mb-2">
          Filter by Batch ID
        </label>
        <input
          type="number"
          value={batchId}
          onChange={(e) => setBatchId(e.target.value)}
          className="w-full md:w-64 px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500"
          placeholder="Enter batch ID"
        />
      </div>

      {loading && (
        <div className="flex items-center justify-center p-6">
          <Loader className="w-6 h-6 animate-spin text-indigo-600 mr-2" />
          <span>Loading students...</span>
        </div>
      )}

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg flex items-center">
          <AlertCircle className="w-5 h-5 mr-2" />
          {error}
        </div>
      )}

      {!loading && students.length === 0 && (
        <p className="text-gray-600">
          {batchId ? 'No students found for this batch.' : 'Select a batch to view students.'}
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
              {students.map((student) => (
                <tr key={student.studentId} className="border-b hover:bg-gray-50">
                  <td className="p-3 font-medium">{student.studentName}</td>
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
