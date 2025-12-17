// src/App.jsx
import React, { useState } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Header from './components/Header';
import Sidebar from './components/Sidebar';

import LoginPage from './pages/Login';
import { StudentDashboard, TeacherDashboard, AdminDashboard } from './pages/Dashboard';
import StudentsList from './pages/Students';
import ExperimentsList from './pages/Experiments';
import ComplaintsList from './pages/Complaints';
import RecordsPage from './pages/Records';
import AttendancePage from './pages/Attendance';
import BatchesPage from "./pages/Batches";
import SessionsPage from "./pages/Sessions";



function AppLayout({ children, currentView, setCurrentView, sidebarOpen, setSidebarOpen }) {
  return (
    <div className="flex h-screen bg-gray-100">
      <Sidebar sidebarOpen={sidebarOpen} setCurrentView={setCurrentView} />
      <div className="flex-1 flex flex-col overflow-hidden">
        <Header sidebarOpen={sidebarOpen} setSidebarOpen={setSidebarOpen} currentView={currentView} />
        <div className="flex-1 overflow-auto">{children}</div>
      </div>
    </div>
  );
}

function PrivateRoute({ children }) {
  const { currentUser } = useAuth();
  if (!currentUser) return <Navigate to="/login" replace />;
  return children;
}

function RoleDashboard() {
  const { currentUser } = useAuth();
  if (!currentUser) return null;
  if (currentUser.role === 'student') return <StudentDashboard />;
  if (currentUser.role === 'teacher') return <TeacherDashboard />;
  if (currentUser.role === 'admin') return <AdminDashboard />;
  return <div className="p-6">No dashboard for role.</div>;
}

export default function AppRoot() {
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const [currentView, setCurrentView] = useState('dashboard');

  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage setCurrentView={setCurrentView} />} />

          <Route path="/*" element={
            <PrivateRoute>
              <AppLayout
                currentView={currentView}
                setCurrentView={(v) => { setCurrentView(v); }}
                sidebarOpen={sidebarOpen}
                setSidebarOpen={setSidebarOpen}
              >
                <Routes>
                  <Route path="/" element={<RoleDashboard />} />
                  <Route path="/students" element={<StudentsList />} />
                  <Route path="/experiments" element={<ExperimentsList />} />
                  <Route path="/complaints" element={<ComplaintsList />} />

                  <Route path="/records" element={<RecordsPage />} />
                  <Route path="/attendance" element={<AttendancePage />} />

                   <Route path="/batches" element={<BatchesPage />} />
                  <Route path="/sessions" element={<SessionsPage />} />

                 



                  <Route path="*" element={<div className="p-6">Coming soon</div>} />
                </Routes>
              </AppLayout>
            </PrivateRoute>
          } />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
