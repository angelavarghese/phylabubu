// src/components/Header.jsx
import React from 'react';
import { Menu, X } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function Header({ sidebarOpen, setSidebarOpen, currentView }) {
  const { currentUser } = useAuth();

  return (
    <div className="bg-white shadow-sm px-6 py-4 flex items-center justify-between">
      <div className="flex items-center">
        <button onClick={() => setSidebarOpen(!sidebarOpen)} className="mr-4">
          {sidebarOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
        </button>
        <h1 className="text-2xl font-bold text-gray-800 capitalize">{currentView}</h1>
      </div>
      <div className="flex items-center">
        <span className="text-gray-600 mr-2">{currentUser?.name}</span>
        <div className="w-10 h-10 bg-indigo-600 rounded-full flex items-center justify-center text-white font-bold">
          {currentUser?.name?.charAt(0) || 'U'}
        </div>
      </div>
    </div>
  );
}
