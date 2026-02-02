import React, { useEffect, useState } from 'react';
import { Users, Loader, AlertCircle } from 'lucide-react';
import apiClient from '../api/client';

export default function TeachersPage() {
  const [teachers, setTeachers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchTeachers = async () => {
      try {
        setLoading(true);
        const response = await apiClient.get('/teachers');
        setTeachers(response.data);
        setError(null);
      } catch (err) {
        setError(err.response?.data?.message || 'Failed to fetch teachers');
        console.error('Error fetching teachers:', err);
      } finally {
        setLoading(false);
      }
    };

    fetchTeachers();
  }, []);

  return (
    <div className="p-6">
      <h1 className="text-3xl font-bold mb-6 flex items-center gap-2">
        <Users className="w-8 h-8 text-indigo-600" />
        Teachers
      </h1>

      {loading && (
        <div className="flex items-center justify-center p-12">
          <Loader className="w-6 h-6 animate-spin text-indigo-600 mr-2" />
          <span className="text-gray-600">Loading teachers...</span>
        </div>
      )}

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg flex items-center">
          <AlertCircle className="w-5 h-5 mr-2" />
          {error}
        </div>
      )}

      {!loading && !error && teachers.length === 0 && (
        <p className="text-gray-600 text-center py-8">No teachers found.</p>
      )}

      {!loading && !error && teachers.length > 0 && (
        <div className="bg-white rounded-lg shadow overflow-hidden">
          <table className="w-full">
            <thead className="bg-indigo-600 text-white">
              <tr>
                <th className="p-3 text-left">Name</th>
                <th className="p-3 text-left">Email</th>
                <th className="p-3 text-left">Department</th>
                <th className="p-3 text-left">Qualifications</th>
              </tr>
            </thead>
            <tbody>
              {teachers.map((teacher) => (
                <tr key={teacher.teacherId} className="border-b hover:bg-gray-50 transition">
                  <td className="p-3 font-medium">{teacher.teacherName}</td>
                  <td className="p-3">{teacher.teacherEmail}</td>
                  <td className="p-3">{teacher.dept || 'N/A'}</td>
                  <td className="p-3">{teacher.qualification || 'N/A'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
