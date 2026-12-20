// src/App.jsx
import React, { useEffect, useState } from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { useAuth } from './context/useAuth';
import ProtectedRoute from './components/ProtectedRoute';
import { FORBIDDEN_RESPONSE_EVENT } from './api/client';
import Header from './components/Header';
import Sidebar from './components/Sidebar';
import LoginPage from './pages/Login';
import { StudentDashboard, TeacherDashboard, AdminDashboard, StaffDashboard } from './pages/Dashboard';
import StudentsList from './pages/Students';
import TeachersPage from './pages/Teachers';
import ExperimentsList from './pages/Experiments';
import ComplaintsList from './pages/Complaints';
import RecordsPage from './pages/Records';
import AttendancePage from './pages/Attendance';
import BatchesPage from './pages/Batches';
import SessionsPage from './pages/Sessions';
import TeacherAttendancePage from './pages/TeacherAttendance';
import TeacherStudentsPage from './pages/TeacherStudents';
import SessionAttendance from './pages/SessionAttendance';
import SessionExperimentRecords from './pages/SessionExperimentRecords';
import AssignExperiments from './pages/AssignExperiments';
import OAuth2Callback from './pages/OAuth2Callback';
import Calendar from './pages/Calendar';
import Reports from './pages/Reports';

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

function RoleDashboard() {
  const { currentUser } = useAuth();

  if (!currentUser) return null;

  switch (currentUser.role) {
    case 'student':
      return <StudentDashboard user={currentUser} />;
    case 'teacher':
      return <TeacherDashboard user={currentUser} />;
    case 'staff':
      return <StaffDashboard user={currentUser} />;
    case 'admin':
      return <AdminDashboard user={currentUser} />;
    default:
      return <div className="p-6">No dashboard available for role: {currentUser.role}</div>;
  }
}

export default function AppRoot() {
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const [currentView, setCurrentView] = useState('dashboard');
  const [forbiddenMessage, setForbiddenMessage] = useState('');

  useEffect(() => {
    const showForbiddenMessage = () => setForbiddenMessage('You are not permitted to perform this action.');
    window.addEventListener(FORBIDDEN_RESPONSE_EVENT, showForbiddenMessage);
    return () => window.removeEventListener(FORBIDDEN_RESPONSE_EVENT, showForbiddenMessage);
  }, []);

  return (
    <AuthProvider>
      <BrowserRouter>
        {forbiddenMessage && (
          <div role="alert" className="fixed top-4 right-4 z-[100] rounded border border-red-300 bg-red-50 px-4 py-3 text-red-700 shadow">
            <span>{forbiddenMessage}</span>
            <button type="button" className="ml-4 font-bold" onClick={() => setForbiddenMessage('')} aria-label="Dismiss">
              x
            </button>
          </div>
        )}
        <Routes>
          <Route path="/login" element={<LoginPage setCurrentView={setCurrentView} />} />
          <Route path="/oauth2/callback" element={<OAuth2Callback />} />

          <Route path="/*" element={
            <ProtectedRoute>
              <AppLayout
                currentView={currentView}
                setCurrentView={setCurrentView}
                sidebarOpen={sidebarOpen}
                setSidebarOpen={setSidebarOpen}
              >
                <Routes>
                  <Route path="/" element={<RoleDashboard />} />
                  <Route path="/students" element={<ProtectedRoute roles={['staff', 'teacher']}><StudentsList /></ProtectedRoute>} />
                  <Route path="/teachers" element={<ProtectedRoute roles={['staff', 'teacher']}><TeachersPage /></ProtectedRoute>} />
                  <Route path="/experiments" element={<ProtectedRoute roles={['staff', 'teacher', 'student']}><ExperimentsList /></ProtectedRoute>} />
                  <Route path="/complaints" element={<ProtectedRoute roles={['staff', 'teacher', 'student']}><ComplaintsList /></ProtectedRoute>} />
                  <Route path="/records" element={<ProtectedRoute roles={['staff', 'teacher', 'student']}><RecordsPage /></ProtectedRoute>} />
                  <Route path="/attendance" element={<ProtectedRoute roles={['staff', 'teacher', 'student']}><AttendancePage /></ProtectedRoute>} />
                  <Route path="/batches" element={<ProtectedRoute roles={['staff', 'teacher', 'student']}><BatchesPage /></ProtectedRoute>} />
                  <Route path="/sessions" element={<ProtectedRoute roles={['staff', 'teacher']}><SessionsPage /></ProtectedRoute>} />
                  <Route path="/calendar" element={<ProtectedRoute roles={['staff', 'teacher', 'student']}><Calendar /></ProtectedRoute>} />
                  <Route path="/reports" element={<ProtectedRoute roles={['staff']}><Reports /></ProtectedRoute>} />
                  <Route path="/teacher/attendance" element={<ProtectedRoute roles={['staff', 'teacher']}><TeacherAttendancePage /></ProtectedRoute>} />
                  <Route path="/teacher/students" element={<ProtectedRoute roles={['staff', 'teacher']}><TeacherStudentsPage /></ProtectedRoute>} />
                  <Route path="/session-attendance/:sessionId" element={<ProtectedRoute roles={['staff', 'teacher']}><SessionAttendance /></ProtectedRoute>} />
                  <Route path="/session-experiment-records/:sessionId" element={<ProtectedRoute roles={['staff', 'teacher']}><SessionExperimentRecords /></ProtectedRoute>} />
                  <Route path="/assign-experiments/:sessionId" element={<ProtectedRoute roles={['staff', 'teacher']}><AssignExperiments /></ProtectedRoute>} />

                  <Route path="*" element={<div className="p-6">Coming soon</div>} />
                </Routes>
              </AppLayout>
            </ProtectedRoute>
          } />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
