// src/pages/Dashboard.jsx
import React, { useEffect, useState } from 'react';
import { Calendar, FileText, AlertCircle, Users, ClipboardList, ArrowRight, Clock, CheckCircle, Award } from 'lucide-react';
import useDashboard from '../hooks/useDashboard';
import apiClient from '../api/client';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function StudentDashboard({ user }) {
  const [stats, setStats] = useState({
    pendingRecords: 0,
    upcomingSessions: 0,
    openComplaints: 0,
    nextExperiment: null,
    attendancePercentage: 0,
    totalSessions: 0,
    presentCount: 0,
    totalScore: 0,
    averageScore: 0,
    verifiedCount: 0
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      if (!user?.id) return;
      try {
        // Fetch student details to get batch info
        const studentRes = await apiClient.get(`/students/${user.id}`);
        const student = studentRes.data;
        const batchId = student.batchId || student.batch?.batchId;

        const [recordsRes, sessionsRes, complaintsRes, attendanceRes, scoreRes] = await Promise.all([
          apiClient.get(`/experiment-records?studentId=${user.id}`),
          batchId ? apiClient.get(`/sessions?batchId=${batchId}`) : Promise.resolve({ data: [] }),
          apiClient.get('/complaints'),
          apiClient.get(`/students/${user.id}/attendance-percentage`),
          apiClient.get(`/students/${user.id}/total-score`)
        ]);

        const records = recordsRes.data || [];
        const pendingList = records.filter(r => r.status !== 'COMPLETED' && r.status !== 'VERIFIED');
        const pendingRecords = pendingList.length;
        
        // Find the most recent pending experiment name
        const nextExperiment = pendingList.length > 0 ? pendingList[pendingList.length - 1].expName : null;

        const sessions = sessionsRes.data || [];
        const today = new Date().toISOString().split('T')[0];
        const upcomingSessions = sessions.filter(s => s.sessionDate >= today).length;

        const complaints = complaintsRes.data || [];
        const openComplaints = complaints.filter(c => c.studentId === user.id && c.status !== 'resolved').length;

        const attendanceData = attendanceRes.data || {};
        const attendancePercentage = attendanceData.attendancePercentage || 0;
        const totalSessions = attendanceData.totalSessions || 0;
        const presentCount = attendanceData.presentCount || 0;

        const scoreData = scoreRes.data || {};
        const totalScore = scoreData.totalScore || 0;
        const averageScore = scoreData.averageScore || 0;
        const verifiedCount = scoreData.verifiedCount || 0;

        setStats({ 
          pendingRecords, 
          upcomingSessions, 
          openComplaints, 
          nextExperiment,
          attendancePercentage,
          totalSessions,
          presentCount,
          totalScore,
          averageScore,
          verifiedCount
        });
      } catch (e) {
        console.error("Failed to fetch student stats", e);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, [user]);

  return (
    <div className="p-6">
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-6 mb-8">
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Pending Records</p>
              <p className="text-3xl font-bold text-indigo-600">{loading ? '—' : stats.pendingRecords}</p>
              {stats.nextExperiment && (
                <p className="text-xs text-indigo-500 mt-1 truncate max-w-[150px]" title={stats.nextExperiment}>
                  Next: {stats.nextExperiment}
                </p>
              )}
            </div>
            <FileText className="w-12 h-12 text-indigo-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Upcoming Sessions</p>
              <p className="text-3xl font-bold text-green-600">{loading ? '—' : stats.upcomingSessions}</p>
            </div>
            <Calendar className="w-12 h-12 text-green-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Attendance</p>
              <p className="text-3xl font-bold text-blue-600">{loading ? '—' : `${stats.attendancePercentage}%`}</p>
              <p className="text-xs text-gray-500 mt-1">
                {stats.presentCount}/{stats.totalSessions} sessions
              </p>
            </div>
            <CheckCircle className="w-12 h-12 text-blue-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Total Score</p>
              <p className="text-3xl font-bold text-purple-600">{loading ? '—' : stats.totalScore}</p>
              <p className="text-xs text-gray-500 mt-1">
                Avg: {stats.averageScore} ({stats.verifiedCount} verified)
              </p>
            </div>
            <Award className="w-12 h-12 text-purple-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Open Complaints</p>
              <p className="text-3xl font-bold text-orange-600">{loading ? '—' : stats.openComplaints}</p>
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
              <p className="text-sm text-gray-600">Transistor Characteristics - Score: 28</p>
            </div>
          </div>
          <div className="flex items-center p-4 bg-yellow-50 rounded-lg">
            <div>
              <p className="font-semibold">New Session Scheduled</p>
              <p className="text-sm text-gray-600">Physics Lab - Jan 1, 2026</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

export function StaffDashboard({ user }) {
  const [pendingComplaints, setPendingComplaints] = useState([]);
  const [totalComplaints, setTotalComplaints] = useState(0);
  const [sessionsToday, setSessionsToday] = useState(0);
  const navigate = useNavigate();

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [complaintsRes, sessionsRes] = await Promise.all([
          apiClient.get('/complaints'),
          apiClient.get('/sessions')
        ]);

        const complaints = complaintsRes.data || [];
        const pending = complaints.filter(c => c.status === 'pending');
        setPendingComplaints(pending);
        setTotalComplaints(complaints.length);

        const sessions = sessionsRes.data || [];
        const today = new Date().toISOString().split('T')[0];
        setSessionsToday(sessions.filter(s => s.sessionDate === today).length);
      } catch (e) {
        console.error('Failed to fetch data:', e);
      }
    };
    fetchData();
  }, []);

  return (
    <div className="p-6">
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Sessions Today</p>
              <p className="text-3xl font-bold text-blue-600">{sessionsToday}</p>
            </div>
            <Clock className="w-12 h-12 text-blue-600 opacity-20" />
          </div>
        </div>
        <div className="bg-white p-6 rounded-lg shadow">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Total Complaints</p>
              <p className="text-3xl font-bold text-gray-700">{totalComplaints}</p>
            </div>
            <AlertCircle className="w-12 h-12 text-gray-600 opacity-20" />
          </div>
        </div>
        <div
          className="bg-white p-6 rounded-lg shadow cursor-pointer hover:shadow-md transition"
          onClick={() => navigate('/complaints')}
        >
          <div className="flex items-center justify-between">
            <div>
              <p className="text-gray-600 text-sm">Pending Complaints</p>
              <p className="text-3xl font-bold text-red-600">{pendingComplaints.length}</p>
            </div>
            <AlertCircle className="w-12 h-12 text-red-600 opacity-20" />
          </div>
        </div>
      </div>

      <div className="bg-white rounded-lg shadow p-6">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-xl font-bold text-gray-800">Pending Complaints</h3>
          <button
            onClick={() => navigate('/complaints')}
            className="text-indigo-600 hover:text-indigo-800 flex items-center gap-1 text-sm font-medium"
          >
            View All <ArrowRight className="w-4 h-4" />
          </button>
        </div>

        {pendingComplaints.length === 0 ? (
          <p className="text-gray-500">No pending complaints.</p>
        ) : (
          <div className="space-y-4">
            {pendingComplaints.slice(0, 5).map(c => (
              <div key={c.complaintId} className="border-b pb-4 last:border-0 last:pb-0 flex justify-between items-start">
                <div>
                  <p className="font-semibold text-gray-800">{c.apparatusName}</p>
                  <p className="text-sm text-gray-600">{c.description}</p>
                  <p className="text-xs text-gray-500 mt-1">{new Date(c.complaintDate).toLocaleDateString()}</p>
                </div>
                <span className="bg-yellow-100 text-yellow-800 text-xs px-2 py-1 rounded-full h-fit">Pending</span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

export default function Dashboard() {
  const { currentUser, loading } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    console.log("Dashboard - currentUser:", currentUser);
    console.log("Dashboard - loading:", loading);
  }, [currentUser, loading]);

  if (loading) {
    return <div className="p-6">Loading...</div>;
  }

  if (!currentUser) {
    console.log("No current user, redirecting to login");
    navigate('/login');
    return null;
  }

  console.log("Rendering dashboard for role:", currentUser.role);

  // Render the appropriate dashboard based on role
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

// Include your TeacherDashboard and AdminDashboard components here
export function TeacherDashboard({ user }) {
  const [stats, setStats] = useState({
    totalStudents: 0,
    myBatches: 0,
    myStudents: 0,
    totalExperiments: 0,
    mySessions: 0,
    recordsToReview: 0
  });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const results = await Promise.allSettled([
          apiClient.get('/batches'),
          apiClient.get('/students'),
          apiClient.get('/experiments_list'),
          apiClient.get('/sessions'),
          apiClient.get('/experiment-records')
        ]);

        const allBatches = results[0].status === 'fulfilled' ? results[0].value.data : [];
        // Filter batches where teacher.teacherId == user.id
        const myBatches = allBatches.filter(b => {
          const tId = b.teacher?.teacherId || b.teacher?.id || b.teacherId;
          return tId && String(tId) === String(user.id);
        });
        const myBatchIds = myBatches.map(b => b.batchId);

        const allStudents = results[1].status === 'fulfilled' ? results[1].value.data : [];
        // Filter students belonging to my batches
        const myStudents = allStudents.filter(s => {
            const bId = s.batchId || s.batch?.batchId;
            return myBatchIds.includes(bId);
        });

        const allExperiments = results[2].status === 'fulfilled' ? results[2].value.data : [];
        
        const allSessions = results[3].status === 'fulfilled' ? results[3].value.data : [];
        const mySessions = allSessions.filter(s => {
            const bId = s.batchId || s.batch?.batchId;
            return myBatchIds.includes(bId);
        });

        const allRecords = results[4].status === 'fulfilled' ? results[4].value.data : [];
        const myStudentIds = myStudents.map(s => s.studentId || s.id);
        const recordsToReview = allRecords.filter(r => {
            const sId = r.studentId || r.student?.studentId;
            return myStudentIds.includes(sId) && r.status === 'COMPLETED';
        }).length;

        setStats({
          totalStudents: allStudents.length,
          myBatches: myBatches.length,
          myStudents: myStudents.length,
          totalExperiments: allExperiments.length,
          mySessions: mySessions.length,
          recordsToReview
        });
      } catch (e) {
        console.error("Failed to fetch teacher stats", e);
      } finally {
        setLoading(false);
      }
    };

    if (user?.id) {
      fetchData();
    }
  }, [user]);

  const cards = [
    { label: 'Total Students', value: stats.totalStudents, icon: Users, color: 'text-indigo-600' },
    { label: 'My Batches', value: stats.myBatches, icon: ClipboardList, color: 'text-purple-600' },
    { label: 'My Students', value: stats.myStudents, icon: Users, color: 'text-blue-600' },
    { label: 'Experiments', value: stats.totalExperiments, icon: FileText, color: 'text-orange-600' },
    { label: 'My Sessions', value: stats.mySessions, icon: Calendar, color: 'text-green-600' },
    { label: 'Pending Reviews', value: stats.recordsToReview, icon: CheckCircle, color: 'text-red-600' },
  ];

  return (
    <div className="p-6">
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        {cards.map((card, index) => (
          <div key={index} className="bg-white p-6 rounded-lg shadow">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-gray-600 text-sm">{card.label}</p>
                <p className={`text-3xl font-bold ${card.color}`}>{loading ? '—' : card.value}</p>
              </div>
              <card.icon className={`w-12 h-12 ${card.color} opacity-20`} />
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export function AdminDashboard({ user }) {
  // Your AdminDashboard implementation
  return <div>Admin Dashboard</div>;
}
