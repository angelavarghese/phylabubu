// src/pages/Dashboard.jsx
import React from 'react';
import { Calendar, FileText, AlertCircle, Users, ClipboardList } from 'lucide-react';
import { mockData } from '../data/mockData';

export function StudentDashboard(){ /* small version of your earlier component */
  return (
    <div className="p-6">
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Pending Records</p>
              <p className="text-3xl font-bold text-indigo-600">2</p>
            </div>
            <FileText className="w-12 h-12 text-indigo-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Upcoming Sessions</p>
              <p className="text-3xl font-bold text-green-600">3</p>
            </div>
            <Calendar className="w-12 h-12 text-green-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Open Complaints</p>
              <p className="text-3xl font-bold text-orange-600">1</p>
            </div>
            <AlertCircle className="w-12 h-12 text-orange-600 opacity-20" />
          </div>
        </div>
      </div>

      <div className="bg-white rounded-lg shadow p-6">
        <h3 className="text-xl font-bold mb-4">Recent Activity</h3>
        <div className="space-y-4">
          <div className="flex items-center p-4 bg-blue-50 rounded-lg">
            <div>
              <p className="font-semibold">Experiment Graded</p>
              <p className="text-sm text-gray-600">Data Structures Lab - Grade: A</p>
            </div>
          </div>
          <div className="flex items-center p-4 bg-yellow-50 rounded-lg">
            <div>
              <p className="font-semibold">New Session Scheduled</p>
              <p className="text-sm text-gray-600">Digital Logic Lab - Nov 25, 2025</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export function TeacherDashboard(){
  return (
    <div className="p-6">
      <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Total Batches</p>
              <p className="text-3xl font-bold text-indigo-600">2</p>
            </div>
            <Users className="w-12 h-12 text-indigo-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Students</p>
              <p className="text-3xl font-bold text-green-600">45</p>
            </div>
            <Users className="w-12 h-12 text-green-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Pending Reviews</p>
              <p className="text-3xl font-bold text-orange-600">8</p>
            </div>
            <FileText className="w-12 h-12 text-orange-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Today's Sessions</p>
              <p className="text-3xl font-bold text-blue-600">2</p>
            </div>
            <Calendar className="w-12 h-12 text-blue-600 opacity-20" />
          </div>
        </div>
      </div>
    </div>
  );
}

export function AdminDashboard(){
  return (
    <div className="p-6">
      <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Total Students</p>
              <p className="text-3xl font-bold text-indigo-600">{mockData.students.length}</p>
            </div>
            <Users className="w-12 h-12 text-indigo-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Total Teachers</p>
              <p className="text-3xl font-bold text-green-600">{mockData.teachers.length}</p>
            </div>
            <Users className="w-12 h-12 text-green-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Active Batches</p>
              <p className="text-3xl font-bold text-purple-600">{mockData.batches.length}</p>
            </div>
            <ClipboardList className="w-12 h-12 text-purple-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Pending Complaints</p>
              <p className="text-3xl font-bold text-red-600">
                {mockData.complaints.filter(c => c.status === 'pending').length}
              </p>
            </div>
            <AlertCircle className="w-12 h-12 text-red-600 opacity-20" />
          </div>
        </div>
      </div>
    </div>
  );
}
