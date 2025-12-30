// src/pages/Attendance.jsx
import React, { useState, useEffect } from "react";
import { useAuth } from "../context/AuthContext";
import { Calendar, Loader, AlertCircle } from "lucide-react";
import apiClient from "../api/client";

export default function AttendancePage() {
  const { currentUser } = useAuth();
  const [records, setRecords] = useState([]);
  const [sessionDates, setSessionDates] = useState({});
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchAttendance = async () => {
      setLoading(true);
      setError(null);
      try {
        const response = await apiClient.get(
          `/attendance-records?studentId=${currentUser?.id}`
        );
        const data = response.data || [];
        setRecords(data);

        // fetch session dates for each unique sessionId
        const uniqueIds = Array.from(new Set(data.map(r => r.sessionId).filter(Boolean)));
        if (uniqueIds.length > 0) {
          const sessionsMap = {};
          await Promise.all(uniqueIds.map(async (sid) => {
            try {
              const res = await apiClient.get(`/sessions/${sid}`);
              sessionsMap[sid] = res.data?.sessionDate || null;
            } catch (e) {
              sessionsMap[sid] = null;
            }
          }));
          setSessionDates(sessionsMap);
        }
      } catch (err) {
        setError(err.message || "Failed to fetch attendance records");
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    if (currentUser?.id) {
      fetchAttendance();
    }
  }, [currentUser?.id]);

  return (
    <div className="p-6">
      <h1 className="text-2xl font-semibold mb-6 flex items-center gap-2">
        <Calendar className="w-6 h-6 text-indigo-600" />
        Attendance
      </h1>

      {loading && (
        <div className="flex items-center justify-center p-6">
          <Loader className="w-6 h-6 animate-spin text-indigo-600 mr-2" />
          <span className="text-gray-600">Loading attendance records...</span>
        </div>
      )}

      {error && (
        <div className="bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-lg flex items-center">
          <AlertCircle className="w-5 h-5 mr-2" />
          {error}
        </div>
      )}


      {!loading && records.length === 0 ? (
        <p className="text-gray-600">No attendance records found.</p>
      ) : !loading ? (
        <div className="bg-white rounded-lg shadow overflow-x-auto">
          <table className="w-full">
            <thead className="bg-indigo-600 text-white">
              <tr>
                <th className="p-3 text-left">Session ID</th>
                <th className="p-3 text-left">Status</th>
                <th className="p-3 text-left">Date</th>
              </tr>
            </thead>
            <tbody>
              {records.map((entry) => (
                <tr key={entry.id} className="border-b hover:bg-gray-50">
                  <td className="p-3">{entry.sessionId}</td>
                  <td
                    className={`p-3 font-medium ${
                      entry.status === "present"
                        ? "text-green-600"
                        : entry.status === "absent"
                        ? "text-red-600"
                        : "text-gray-600"
                    }`}
                  >
                    {entry.status}
                  </td>
                  <td className="p-3 text-gray-600">
                    {sessionDates[entry.sessionId]
                      ? new Date(sessionDates[entry.sessionId]).toLocaleDateString()
                      : entry.sessionDate
                      ? new Date(entry.sessionDate).toLocaleDateString()
                      : 'Unknown'
                    }
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : null}
    </div>
  );
}
