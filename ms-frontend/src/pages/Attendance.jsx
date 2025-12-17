// src/pages/Attendance.jsx
import React from "react";
import { mockData } from "../data/mockData";
import { useAuth } from "../context/AuthContext";
import { Calendar } from "lucide-react";

export default function AttendancePage() {
  const { currentUser } = useAuth();

  const studentAttendance = mockData.attendance.filter(
    (a) => a.studentId === currentUser.id
  );

  return (
    <div className="p-6">
      <h1 className="text-2xl font-semibold mb-6 flex items-center gap-2">
        <Calendar className="w-6 h-6 text-indigo-600" />
        Attendance
      </h1>

      {studentAttendance.length === 0 ? (
        <p className="text-gray-600">No attendance records found.</p>
      ) : (
        <table className="w-full bg-white shadow rounded-lg overflow-hidden">
          <thead className="bg-indigo-600 text-white">
            <tr>
              <th className="p-3 text-left">Session ID</th>
              <th className="p-3 text-left">Status</th>
            </tr>
          </thead>
          <tbody>
            {studentAttendance.map((entry) => (
              <tr key={entry.id} className="border-b">
                <td className="p-3">{entry.sessionId}</td>
                <td
                  className={`p-3 font-medium ${
                    entry.status === "present"
                      ? "text-green-600"
                      : "text-red-600"
                  }`}
                >
                  {entry.status}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
