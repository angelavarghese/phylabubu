// src/pages/Students.jsx
import React from 'react';
import { mockData } from '../data/mockData';

export default function StudentsList(){
  return (
    <div className="p-6">
      <div className="bg-white rounded-lg shadow">
        <div className="p-6 border-b flex items-center justify-between">
          <h2 className="text-2xl font-bold">Students</h2>
          <button className="bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700">
            Add Student
          </button>
        </div>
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
              {mockData.students.map(student => (
                <tr key={student.id} className="border-b hover:bg-gray-50">
                  <td className="p-4">{student.usn}</td>
                  <td className="p-4">{student.name}</td>
                  <td className="p-4">{student.email}</td>
                  <td className="p-4">Batch {mockData.batches.find(b => b.id === student.batchId)?.batchNo}</td>
                  <td className="p-4">
                    <button className="text-indigo-600 hover:text-indigo-800 mr-3">Edit</button>
                    <button className="text-red-600 hover:text-red-800">Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
