
// src/pages/Complaints.jsx
import React, { useState } from 'react';
import { AlertCircle, Plus, Loader, CheckCircle } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import apiClient from '../api/client';

import { useComplaints } from '../hooks/useComplaints';
export default function ComplaintsList() {
  const { currentUser } = useAuth();
  const { complaints, loading, error, createComplaint } = useComplaints();
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    apparatusName: '',
    description: '',
  });
  const [submitting, setSubmitting] = useState(false);

  // Filter complaints: Students see only their own; Staff/Teachers see all
  const displayedComplaints = currentUser?.role === 'student'
    ? complaints.filter(c => c.studentId === currentUser.id)
    : complaints;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await createComplaint({
        ...formData,
        studentId: currentUser?.id,
        complaintDate: new Date().toISOString(),
        status: 'pending',
      });
      setFormData({ apparatusName: '', description: '' });
      setShowForm(false);
    } catch (err) {
      console.error('Failed to create complaint:', err);
    } finally {
      setSubmitting(false);
    }
  };

  const handleResolve = async (complaintId) => {
    if (!window.confirm('Mark this complaint as resolved?')) return;
    try {
      await apiClient.put(`/complaints/${complaintId}`, { status: 'resolved', resolvedBy: currentUser?.id });
      // Reload to reflect changes since we don't have access to the hook's state setter
      window.location.reload();
    } catch (err) {
      console.error('Failed to resolve complaint:', err);
      alert('Failed to resolve complaint');
    }
  };

  return (
    <div className="p-6">
      <div className="bg-white rounded-lg shadow">
        <div className="p-6 border-b flex items-center justify-between">
          <h2 className="text-2xl font-bold">Complaints</h2>
          {currentUser?.role === 'student' && (
            <button onClick={() => setShowForm(!showForm)} className="bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700 flex items-center gap-2">
              <Plus className="w-4 h-4" />
              File Complaint
            </button>
          )}
        </div>
        {showForm && currentUser?.role === 'student' && (
          <div className="p-6 border-b bg-blue-50">
            <h3 className="text-lg font-semibold mb-4">File a New Complaint</h3>
            <form onSubmit={handleSubmit} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Apparatus/Equipment Name</label>
                <input type="text" required value={formData.apparatusName} onChange={(e) => setFormData({ ...formData, apparatusName: e.target.value })} className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500" placeholder="e.g., Oscilloscope, Computer #5" />
              </div>
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">Description</label>
                <textarea required value={formData.description} onChange={(e) => setFormData({ ...formData, description: e.target.value })} className="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500" placeholder="Describe the issue..." rows="4" />
              </div>
              <div className="flex gap-2">
                <button type="submit" disabled={submitting} className="bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700 disabled:opacity-50 flex items-center gap-2">
                  {submitting && <Loader className="w-4 h-4 animate-spin" />}
                  Submit Complaint
                </button>
                <button type="button" onClick={() => setShowForm(false)} className="bg-gray-300 text-gray-700 px-4 py-2 rounded-lg hover:bg-gray-400">Cancel</button>
              </div>
            </form>
          </div>
        )}
        {loading && (
          <div className="flex items-center justify-center p-6">
            <Loader className="w-6 h-6 animate-spin text-indigo-600 mr-2" />
            <span>Loading complaints...</span>
          </div>
        )}
        {error && (
          <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg m-6 flex items-center">
            <AlertCircle className="w-5 h-5 mr-2" />
            {error}
          </div>
        )}
        <div className="p-6">
          <div className="space-y-4">
            {displayedComplaints.length === 0 ? <p className="text-gray-600">No complaints found.</p> : displayedComplaints.map(complaint => (
              <div key={complaint.complaintId} className="border rounded-lg p-4 hover:shadow-md transition">
                <div className="flex items-start justify-between">
                  <div className="flex-1">
                    <div className="flex items-center mb-2">
                      <AlertCircle className="w-5 h-5 text-orange-600 mr-2" />
                      <h3 className="font-bold">{complaint.apparatusName}</h3>
                    </div>
                    <p className="text-gray-600 mb-2">{complaint.description}</p>
                    <p className="text-sm text-gray-500">Filed on: {new Date(complaint.complaintDate).toLocaleDateString()}</p>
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
                  {currentUser?.role === 'staff' && complaint.status === 'pending' && (
                    <button onClick={() => handleResolve(complaint.complaintId)} className="ml-4 text-green-600 hover:text-green-800" title="Mark as Resolved">
                      <CheckCircle className="w-6 h-6" />
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
