// src/pages/Complaints.jsx
import React from 'react';
import { mockData } from '../data/mockData';
import { AlertCircle } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function ComplaintsList() {
  const { currentUser } = useAuth();

  return (
    <div className="p-6">
      <div className="bg-white rounded-lg shadow">
        <div className="p-6 border-b flex items-center justify-between">
          <h2 className="text-2xl font-bold">Complaints</h2>
          {currentUser?.role === 'student' && (
            <button className="bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700">
              File Complaint
            </button>
          )}
        </div>
        <div className="p-6">
          <div className="space-y-4">
            {mockData.complaints.map(complaint => (
              <div key={complaint.id} className="border rounded-lg p-4 hover:shadow-md transition">
                <div className="flex items-start justify-between">
                  <div className="flex-1">
                    <div className="flex items-center mb-2">
                      <AlertCircle className="w-5 h-5 text-orange-600 mr-2" />
                      <h3 className="font-bold">{complaint.apparatusName}</h3>
                    </div>
                    <p className="text-gray-600 mb-2">{complaint.description}</p>
                    <p className="text-sm text-gray-500">Filed on: {complaint.date}</p>
                  </div>
                  <span className={`px-3 py-1 rounded-full text-sm ${
                    complaint.status === 'resolved' 
                      ? 'bg-green-100 text-green-700' 
                      : complaint.status === 'pending'
                      ? 'bg-yellow-100 text-yellow-700'
                      : 'bg-gray-100 text-gray-700'
                  }`}>
                    {complaint.status}
                  </span>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
