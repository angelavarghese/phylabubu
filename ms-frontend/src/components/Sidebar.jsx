// src/components/Sidebar.jsx
import React from 'react';
import {
  Home, BookOpen, FileText, Calendar, AlertCircle,
  Users, ClipboardList, LogOut
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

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
      { icon: Users, label: 'Batches', path: '/batches' },
      { icon: Calendar, label: 'Sessions', path: '/sessions' },
      { icon: FileText, label: 'Review Records', path: '/records' },
      { icon: BookOpen, label: 'Experiments', path: '/experiments' },
    ],
    admin: [
      { icon: Home, label: 'Dashboard', path: '/' },
      { icon: Users, label: 'Students', path: '/students' },
      { icon: Users, label: 'Teachers', path: '/teachers' },
      { icon: ClipboardList, label: 'Batches', path: '/batches' },
      { icon: AlertCircle, label: 'Complaints', path: '/complaints' },
      { icon: FileText, label: 'Reports', path: '/reports' },
    ],
  };

  const items = menuItems[currentUser?.role] || [];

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
