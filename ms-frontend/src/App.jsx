// src/App.jsx
import React, { useState } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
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

function PrivateRoute({ children }) {
  const { currentUser, loading } = useAuth();

  if (loading) {
    return <div className="flex items-center justify-center h-screen">Loading...</div>;
  }

  if (!currentUser) {
    return <Navigate to="/login" replace />;
  }

  return children;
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

  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/login" element={<LoginPage setCurrentView={setCurrentView} />} />
          <Route path="/oauth2/callback" element={<OAuth2Callback />} />

          <Route path="/*" element={
            <PrivateRoute>
              <AppLayout
                currentView={currentView}
                setCurrentView={setCurrentView}
                sidebarOpen={sidebarOpen}
                setSidebarOpen={setSidebarOpen}
              >
                <Routes>
                  <Route path="/" element={<RoleDashboard />} />
                  <Route path="/students" element={<StudentsList />} />
                  <Route path="/teachers" element={<TeachersPage />} />
                  <Route path="/experiments" element={<ExperimentsList />} />
                  <Route path="/complaints" element={<ComplaintsList />} />
                  <Route path="/records" element={<RecordsPage />} />
                  <Route path="/attendance" element={<AttendancePage />} />
                  <Route path="/batches" element={<BatchesPage />} />
                  <Route path="/sessions" element={<SessionsPage />} />
                  <Route path="/calendar" element={<Calendar />} />
                  <Route path="/reports" element={<Reports />} />

                  {/* Teacher routes */}
                  <Route path="/teacher/attendance" element={<TeacherAttendancePage />} />
                  <Route path="/teacher/students" element={<TeacherStudentsPage />} />
                  <Route path="/session-attendance/:sessionId" element={<SessionAttendance />} />
                  <Route path="/session-experiment-records/:sessionId" element={<SessionExperimentRecords />} />
                  <Route path="/assign-experiments/:sessionId" element={<AssignExperiments />} />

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
