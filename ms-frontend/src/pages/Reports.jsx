// src/pages/Reports.jsx
import React, { useState, useEffect } from 'react';
import { BarChart3, PieChart, Download, Calendar, CheckCircle, XCircle } from 'lucide-react';
import apiClient from '../api/client';
import { useAuth } from '../context/useAuth';

export default function Reports() {
  const { currentUser } = useAuth();
  const [batches, setBatches] = useState([]);
  const [sessions, setSessions] = useState([]);
  const [selectedBatch, setSelectedBatch] = useState('');
  const [selectedSession, setSelectedSession] = useState('');
  const [reportType, setReportType] = useState('session'); // 'session' or 'batch'
  const [analytics, setAnalytics] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetchBatches();
  }, [currentUser]);

  useEffect(() => {
    if (selectedBatch) {
      fetchSessions(selectedBatch);
    }
  }, [selectedBatch]);

  const fetchBatches = async () => {
    try {
      const response = await apiClient.get('/batches');
      let batchList = response.data || [];
      
      // Filter batches for teachers
      if (currentUser?.role === 'teacher') {
        batchList = batchList.filter(batch => String(batch.teacherId) === String(currentUser.id));
      }
      
      setBatches(batchList);
    } catch (error) {
      console.error('Failed to fetch batches:', error);
    }
  };

  const fetchSessions = async (batchId) => {
    try {
      const response = await apiClient.get(`/sessions?batchId=${batchId}`);
      setSessions(response.data || []);
    } catch (error) {
      console.error('Failed to fetch sessions:', error);
    }
  };

  const generateReport = async () => {
    if (reportType === 'session' && !selectedSession) {
      alert('Please select a session');
      return;
    }
    if (reportType === 'batch' && !selectedBatch) {
      alert('Please select a batch');
      return;
    }

    setLoading(true);
    try {
      const endpoint = reportType === 'session' 
        ? `/reports/session/${selectedSession}`
        : `/reports/batch/${selectedBatch}`;
      
      const response = await apiClient.get(endpoint);
      setAnalytics(response.data);
    } catch (error) {
      console.error('Failed to generate report:', error);
      alert('Failed to generate report');
    } finally {
      setLoading(false);
    }
  };

  const exportToCSV = () => {
    if (!analytics) return;

    let csvContent = "data:text/csv;charset=utf-8,";
    
    if (reportType === 'session') {
      csvContent += "Session Analytics Report\n\n";
      csvContent += `Session ID,${analytics.sessionId}\n`;
      csvContent += `Session Date,${analytics.sessionDate}\n`;
      csvContent += `Batch ID,${analytics.batchId}\n\n`;
      
      csvContent += "Attendance Statistics\n";
      csvContent += `Total Students,${analytics.totalStudents}\n`;
      csvContent += `Present,${analytics.presentCount}\n`;
      csvContent += `Absent,${analytics.absentCount}\n`;
      csvContent += `Attendance %,${analytics.attendancePercentage}\n\n`;
      
      csvContent += "Experiment Records Statistics\n";
      csvContent += `Total Experiments,${analytics.totalExperiments}\n`;
      csvContent += `Completed,${analytics.completedRecords}\n`;
      csvContent += `Verified,${analytics.verifiedRecords}\n`;
      csvContent += `Pending,${analytics.pendingRecords}\n`;
      csvContent += `Unassigned,${analytics.unassignedRecords}\n`;
      csvContent += `Completion Rate %,${analytics.completionRate}\n`;
      csvContent += `Verification Rate %,${analytics.verificationRate}\n`;
    } else {
      csvContent += "Batch Analytics Report\n\n";
      csvContent += `Batch ID,${analytics.batchId}\n`;
      csvContent += `Total Sessions,${analytics.totalSessions}\n\n`;
      
      csvContent += "Overall Attendance Statistics\n";
      csvContent += `Total Attendance Records,${analytics.totalAttendanceRecords}\n`;
      csvContent += `Total Present,${analytics.totalPresent}\n`;
      csvContent += `Total Absent,${analytics.totalAbsent}\n`;
      csvContent += `Overall Attendance %,${analytics.overallAttendancePercentage}\n\n`;
      
      csvContent += "Overall Experiment Records Statistics\n";
      csvContent += `Total Experiment Records,${analytics.totalExperimentRecords}\n`;
      csvContent += `Total Completed,${analytics.totalCompleted}\n`;
      csvContent += `Total Verified,${analytics.totalVerified}\n`;
      csvContent += `Total Pending,${analytics.totalPending}\n`;
      csvContent += `Total Unassigned,${analytics.totalUnassigned}\n`;
      csvContent += `Overall Completion Rate %,${analytics.overallCompletionRate}\n`;
      csvContent += `Overall Verification Rate %,${analytics.overallVerificationRate}\n`;
    }

    const encodedUri = encodeURI(csvContent);
    const link = document.createElement("a");
    link.setAttribute("href", encodedUri);
    link.setAttribute("download", `report_${reportType}_${Date.now()}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  return (
    <div className="p-6">
      <div className="mb-6">
        <h2 className="text-2xl font-bold text-gray-800 mb-2">Session Analytics Reports</h2>
        <p className="text-gray-600">Generate attendance and record completion reports</p>
      </div>

      <div className="bg-white rounded-lg shadow p-6 mb-6">
        <h3 className="text-lg font-semibold mb-4">Report Configuration</h3>
        
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">Report Type</label>
            <select
              value={reportType}
              onChange={(e) => {
                setReportType(e.target.value);
                setAnalytics(null);
              }}
              className="w-full px-3 py-2 border border-gray-300 rounded-md"
            >
              <option value="session">Session Report</option>
              <option value="batch">Batch Summary</option>
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-2">Select Batch</label>
            <select
              value={selectedBatch}
              onChange={(e) => {
                setSelectedBatch(e.target.value);
                setSelectedSession('');
                setAnalytics(null);
              }}
              className="w-full px-3 py-2 border border-gray-300 rounded-md"
            >
              <option value="">-- Select Batch --</option>
              {batches.map(batch => (
                <option key={batch.batchId} value={batch.batchId}>
                  {batch.batchNo ? `${batch.batchNo} - ${batch.branch}` : `Batch ${batch.batchId}`}
                </option>
              ))}
            </select>
          </div>

          {reportType === 'session' && (
            <div>
              <label className="block text-sm font-medium text-gray-700 mb-2">Select Session</label>
              <select
                value={selectedSession}
                onChange={(e) => {
                  setSelectedSession(e.target.value);
                  setAnalytics(null);
                }}
                className="w-full px-3 py-2 border border-gray-300 rounded-md"
                disabled={!selectedBatch}
              >
                <option value="">-- Select Session --</option>
                {sessions.map(session => (
                  <option key={session.sessionId} value={session.sessionId}>
                    Session {session.sessionId} - {session.sessionDate}
                  </option>
                ))}
              </select>
            </div>
          )}
        </div>

        <button
          onClick={generateReport}
          disabled={loading || (reportType === 'session' && !selectedSession) || !selectedBatch}
          className="px-6 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700 disabled:bg-gray-400 disabled:cursor-not-allowed flex items-center gap-2"
        >
          <BarChart3 className="w-5 h-5" />
          {loading ? 'Generating...' : 'Generate Report'}
        </button>
      </div>

      {analytics && (
        <div className="space-y-6">
          {/* Summary Cards */}
          <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
            <div className="bg-white p-6 rounded-lg shadow">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-gray-600 text-sm">
                    {reportType === 'session' ? 'Total Students' : 'Total Sessions'}
                  </p>
                  <p className="text-3xl font-bold text-blue-600">
                    {reportType === 'session' ? analytics.totalStudents : analytics.totalSessions}
                  </p>
                </div>
                <Calendar className="w-12 h-12 text-blue-600 opacity-20" />
              </div>
            </div>

            <div className="bg-white p-6 rounded-lg shadow">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-gray-600 text-sm">Attendance Rate</p>
                  <p className="text-3xl font-bold text-green-600">
                    {reportType === 'session' 
                      ? `${analytics.attendancePercentage}%`
                      : `${analytics.overallAttendancePercentage}%`
                    }
                  </p>
                </div>
                <CheckCircle className="w-12 h-12 text-green-600 opacity-20" />
              </div>
            </div>

            <div className="bg-white p-6 rounded-lg shadow">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-gray-600 text-sm">Completion Rate</p>
                  <p className="text-3xl font-bold text-purple-600">
                    {reportType === 'session' 
                      ? `${analytics.completionRate}%`
                      : `${analytics.overallCompletionRate}%`
                    }
                  </p>
                </div>
                <PieChart className="w-12 h-12 text-purple-600 opacity-20" />
              </div>
            </div>

            <div className="bg-white p-6 rounded-lg shadow">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-gray-600 text-sm">Verification Rate</p>
                  <p className="text-3xl font-bold text-orange-600">
                    {reportType === 'session' 
                      ? `${analytics.verificationRate}%`
                      : `${analytics.overallVerificationRate}%`
                    }
                  </p>
                </div>
                <CheckCircle className="w-12 h-12 text-orange-600 opacity-20" />
              </div>
            </div>
          </div>

          {/* Detailed Tables */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div className="bg-white rounded-lg shadow p-6">
              <h3 className="text-lg font-semibold mb-4">Attendance Breakdown</h3>
              <div className="space-y-2">
                <div className="flex justify-between py-2 border-b">
                  <span className="text-gray-600">Present</span>
                  <span className="font-semibold text-green-600">
                    {reportType === 'session' ? analytics.presentCount : analytics.totalPresent}
                  </span>
                </div>
                <div className="flex justify-between py-2 border-b">
                  <span className="text-gray-600">Absent</span>
                  <span className="font-semibold text-red-600">
                    {reportType === 'session' ? analytics.absentCount : analytics.totalAbsent}
                  </span>
                </div>
                <div className="flex justify-between py-2 border-b">
                  <span className="text-gray-600">Total</span>
                  <span className="font-semibold">
                    {reportType === 'session' ? analytics.totalStudents : analytics.totalAttendanceRecords}
                  </span>
                </div>
              </div>
            </div>

            <div className="bg-white rounded-lg shadow p-6">
              <h3 className="text-lg font-semibold mb-4">Experiment Records Breakdown</h3>
              <div className="space-y-2">
                <div className="flex justify-between py-2 border-b">
                  <span className="text-gray-600">Verified</span>
                  <span className="font-semibold text-green-600">
                    {reportType === 'session' ? analytics.verifiedRecords : analytics.totalVerified}
                  </span>
                </div>
                <div className="flex justify-between py-2 border-b">
                  <span className="text-gray-600">Completed</span>
                  <span className="font-semibold text-blue-600">
                    {reportType === 'session' ? analytics.completedRecords : analytics.totalCompleted}
                  </span>
                </div>
                <div className="flex justify-between py-2 border-b">
                  <span className="text-gray-600">Pending</span>
                  <span className="font-semibold text-orange-600">
                    {reportType === 'session' ? analytics.pendingRecords : analytics.totalPending}
                  </span>
                </div>
                <div className="flex justify-between py-2 border-b">
                  <span className="text-gray-600">Unassigned</span>
                  <span className="font-semibold text-gray-600">
                    {reportType === 'session' ? analytics.unassignedRecords : analytics.totalUnassigned}
                  </span>
                </div>
                <div className="flex justify-between py-2 border-b">
                  <span className="text-gray-600">Total</span>
                  <span className="font-semibold">
                    {reportType === 'session' ? analytics.totalExperiments : analytics.totalExperimentRecords}
                  </span>
                </div>
              </div>
            </div>
          </div>

          {/* Export Button */}
          <div className="flex justify-end">
            <button
              onClick={exportToCSV}
              className="px-6 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 flex items-center gap-2"
            >
              <Download className="w-5 h-5" />
              Export to CSV
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
