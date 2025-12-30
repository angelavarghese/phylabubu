// src/components/Sidebar.jsx
import React from 'react';
import {
  Home, BookOpen, FileText, Calendar, AlertCircle,
  Users, ClipboardList, LogOut
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import { Mail } from 'lucide-react';
import apiClient from '../api/client';
export default function Sidebar({ sidebarOpen }) {
  const { currentUser, logout } = useAuth();
  const navigate = useNavigate();

  const menuItems = {
    student: [
      { icon: Home, label: 'Dashboard', path: '/' },
      { icon: BookOpen, label: 'Experiments', path: '/experiments' },
      { icon: FileText, label: 'My Records', path: '/records' },
      { icon: Calendar, label: 'Attendance', path: '/attendance' },
      { icon: AlertCircle, label: 'Complaints', path: '/complaints' },
    ],
    teacher: [
      { icon: Home, label: 'Dashboard', path: '/' },
      { icon: Users, label: 'My Students', path: '/teacher/students' },
      { icon: Calendar, label: 'Mark Attendance', path: '/teacher/attendance' },
      { icon: Calendar, label: 'Sessions', path: '/sessions' },
      { icon: FileText, label: 'Review Records', path: '/records' },
      { icon: BookOpen, label: 'Experiments', path: '/experiments' },
    ],
    staff: [
      { icon: Home, label: 'Dashboard', path: '/' },
      { icon: Users, label: 'Students', path: '/students' },
      { icon: Users, label: 'Teachers', path: '/teachers' },
      { icon: ClipboardList, label: 'Batches', path: '/batches' },
      { icon: AlertCircle, label: 'Complaints', path: '/complaints' },
      { icon: FileText, label: 'Reports', path: '/reports' },
    ],
  };

  const items = menuItems[currentUser?.role] || [];

  const handleSendReminders = async () => {
    try {
      const res = await apiClient.get('/batches');
      const myBatches = (res.data || []).filter(b => {
        const tId = b.teacher?.teacherId || b.teacher?.id || b.teacherId;
        return tId && String(tId) === String(currentUser.id);
      });

      if (myBatches.length === 0) {
        alert('No batches found for your account.');
        return;
      }

      let selectedBatchId = null;
      if (myBatches.length === 1) {
        if (confirm(`Send next session reminders to Batch: ${myBatches[0].batchId}?`)) {
          selectedBatchId = myBatches[0].batchId;
        }
      } else {
        const batchOptions = myBatches.map(b => `ID: ${b.batchId} - ${b.batchName}`).join('\n');
        const input = prompt(`Please enter the Batch ID to send reminders:\n${batchOptions}`);
        if (input) {
           const found = myBatches.find(b => String(b.batchId) === input.trim());
           if (found) selectedBatchId = found.batchId;
           else alert('Invalid Batch ID.');
        }
      }

      if (selectedBatchId) {
        await apiClient.post(`/batches/${selectedBatchId}/reminders`);
        alert('Reminders sent successfully.');
      }
    } catch (e) {
      console.error(e);
      alert('Failed to process request.');
    }
  };

  return (
    <div className={`${sidebarOpen ? 'w-64' : 'w-0'} bg-indigo-900 text-white transition-all duration-300 overflow-hidden`}>
      <div className="p-6">
        <div className="flex items-center justify-between mb-8">
          <div className="flex items-center">
            <BookOpen className="w-8 h-8 mr-2" />
            <h2 className="text-xl font-bold">Lab System</h2>
          </div>
        </div>

        <nav>
          {items.map((item, index) => (
            <button
              key={index}
              onClick={() => navigate(item.path)}
              className="w-full flex items-center px-4 py-3 mb-2 rounded-lg hover:bg-indigo-800 transition duration-200"
            >
              <item.icon className="w-5 h-5 mr-3" />
              {item.label}
            </button>
          ))}

          {currentUser?.role === 'teacher' && (
            <button
              onClick={handleSendReminders}
              className="w-full flex items-center px-4 py-3 mb-2 rounded-lg hover:bg-indigo-800 transition duration-200"
            >
              <Mail className="w-5 h-5 mr-3" />
              Send Reminders
            </button>
          )}

          <button
            onClick={() => { logout(); navigate('/login'); }}
            className="w-full flex items-center px-4 py-3 mt-8 rounded-lg hover:bg-red-600 transition duration-200"
          >
            <LogOut className="w-5 h-5 mr-3" />
            Logout
          </button>
        </nav>
      </div>
    </div>
  );
}
